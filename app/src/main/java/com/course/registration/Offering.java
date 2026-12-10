package com.course.registration;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class Offering {
    private final String courseId;
    private final int capacity;
    private final Set<String> enrolled = new LinkedHashSet<>();
    private final List<WaitlistEntry> waitlist = new ArrayList<>();
    private final Set<String> waitlistedLearners = new LinkedHashSet<>();

    public Offering(String courseId, int capacity) {
        if (courseId == null || courseId.isBlank()) throw new IllegalArgumentException("courseId is required");
        if (capacity < 0) throw new IllegalArgumentException("capacity must be non-negative");
        this.courseId = courseId;
        this.capacity = capacity;
    }

    public synchronized Result enroll(String learnerId, boolean hasPrerequisite) {
        validateLearner(learnerId);
        if (enrolled.contains(learnerId)) return Result.alreadyEnrolled(learnerId);
        if (waitlistedLearners.contains(learnerId)) return Result.alreadyWaitlisted(learnerId);
        if (enrolled.size() < capacity) {
            if (!hasPrerequisite) return Result.notEligible(learnerId);
            enrolled.add(learnerId);
            return Result.enrolled(learnerId);
        }
        waitlist.add(new WaitlistEntry(learnerId, hasPrerequisite));
        waitlistedLearners.add(learnerId);
        return Result.waitlisted(learnerId);
    }

    public synchronized Result drop(String learnerId) {
        validateLearner(learnerId);
        if (!enrolled.remove(learnerId)) return Result.notEnrolled(learnerId);

        List<String> promoted = new ArrayList<>();
        for (int i = 0; i < waitlist.size() && enrolled.size() < capacity;) {
            WaitlistEntry entry = waitlist.get(i);
            if (!entry.eligible()) {
                i++;
                continue;
            }
            waitlist.remove(i);
            waitlistedLearners.remove(entry.learnerId());
            enrolled.add(entry.learnerId());
            promoted.add(entry.learnerId());
        }
        return Result.dropped(learnerId, promoted);
    }

    public synchronized Set<String> enrolledLearners() { return Set.copyOf(enrolled); }
    public synchronized List<String> waitlistLearnerIds() {
        return waitlist.stream().map(WaitlistEntry::learnerId).toList();
    }
    public String courseId() { return courseId; }
    public int capacity() { return capacity; }

    private static void validateLearner(String learnerId) {
        if (learnerId == null || learnerId.isBlank()) throw new IllegalArgumentException("learnerId is required");
    }

    public enum Status {
        ENROLLED, WAITLISTED, ALREADY_ENROLLED, ALREADY_WAITLISTED,
        NOT_ELIGIBLE, NOT_ENROLLED, DROPPED
    }

    public record WaitlistEntry(String learnerId, boolean eligible) {}
    public record Result(Status status, String learnerId, List<String> promoted) {
        public static Result enrolled(String id) { return new Result(Status.ENROLLED, id, List.of()); }
        public static Result waitlisted(String id) { return new Result(Status.WAITLISTED, id, List.of()); }
        public static Result alreadyEnrolled(String id) { return new Result(Status.ALREADY_ENROLLED, id, List.of()); }
        public static Result alreadyWaitlisted(String id) { return new Result(Status.ALREADY_WAITLISTED, id, List.of()); }
        public static Result notEligible(String id) { return new Result(Status.NOT_ELIGIBLE, id, List.of()); }
        public static Result notEnrolled(String id) { return new Result(Status.NOT_ENROLLED, id, List.of()); }
        public static Result dropped(String id, List<String> promoted) { return new Result(Status.DROPPED, id, promoted); }
    }
}
