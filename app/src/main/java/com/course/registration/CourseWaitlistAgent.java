package com.course.registration;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CourseWaitlistAgent {
    private final Offering offering;
    private final List<AgentExecution> executionHistory = new ArrayList<>();

    public CourseWaitlistAgent(Offering offering) {
        this.offering = Objects.requireNonNull(offering, "offering is required");
    }

    public synchronized AgentResult handle(AgentCommand command) {
        Objects.requireNonNull(command, "command is required");
        AgentResult result = switch (command) {
            case Enroll enroll -> executeEnrollment(enroll);
            case Drop drop -> executeDrop(drop);
        };
        executionHistory.add(new AgentExecution(
            command.getClass().getSimpleName(), result.learnerId(), result.status(),
            result.promoted(), Instant.now(), result.message()));
        return result;
    }

    private AgentResult executeEnrollment(Enroll enroll) {
        Offering.Result result = offering.enroll(enroll.learnerId(), enroll.hasPrerequisite());
        return new AgentResult(result.status().name(), result.learnerId(), result.promoted(),
            describe(result.status(), "enrollment request"));
    }

    private AgentResult executeDrop(Drop drop) {
        Offering.Result result = offering.drop(drop.learnerId());
        return new AgentResult(result.status().name(), result.learnerId(), result.promoted(),
            describe(result.status(), "drop request"));
    }

    public synchronized List<AgentExecution> executionHistory() { return List.copyOf(executionHistory); }
    public synchronized AgentSnapshot snapshot() {
        return new AgentSnapshot(offering.enrolledLearners().stream().toList(),
            offering.waitlistLearnerIds(), executionHistory());
    }

    private static String describe(Offering.Status status, String operation) {
        return switch (status) {
            case ENROLLED -> "Learner enrolled successfully.";
            case WAITLISTED -> "Learner added to the FIFO waitlist.";
            case ALREADY_ENROLLED -> "Duplicate enrollment ignored; learner is already enrolled.";
            case ALREADY_WAITLISTED -> "Duplicate waitlist request ignored; learner is already waiting.";
            case NOT_ELIGIBLE -> "Prerequisite not satisfied; request rejected.";
            case NOT_ENROLLED -> "Learner is not enrolled; " + operation + " ignored.";
            case DROPPED -> "Learner dropped; eligible waitlist promotion completed.";
        };
    }

    public sealed interface AgentCommand permits Enroll, Drop {}
    public record Enroll(String learnerId, boolean hasPrerequisite) implements AgentCommand {}
    public record Drop(String learnerId) implements AgentCommand {}
    public record AgentResult(String status, String learnerId, List<String> promoted, String message) {}
    public record AgentSnapshot(List<String> enrolled, List<String> waitlisted, List<AgentExecution> history) {}
}
