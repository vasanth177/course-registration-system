package com.course.registration;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/course")
public class CourseController {
    private final CourseWaitlistAgent agent;
    private final Offering offering;
    private final CourseAssistant assistant;

    public CourseController(CourseWaitlistAgent agent, Offering offering, CourseAssistant assistant) {
        this.agent = agent;
        this.offering = offering;
        this.assistant = assistant;
    }

    @PostMapping("/enroll")
    public CourseWaitlistAgent.AgentResult enroll(@RequestBody EnrollRequest request) {
        return agent.handle(new CourseWaitlistAgent.Enroll(request.learnerId(), request.hasPrerequisite()));
    }

    @PostMapping("/drop")
    public CourseWaitlistAgent.AgentResult drop(@RequestBody DropRequest request) {
        return agent.handle(new CourseWaitlistAgent.Drop(request.learnerId()));
    }

    @GetMapping("/snapshot")
    public CourseWaitlistAgent.AgentSnapshot snapshot() {
        return agent.snapshot();
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody ChatRequest request) {
        return ResponseEntity.ok(Map.of("reply", assistant.reply(request.message())));
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("courseId", offering.courseId(), "capacity", offering.capacity(),
            "enrolled", offering.enrolledLearners().size(),
            "waitlisted", List.copyOf(offering.waitlistLearnerIds()).size());
    }

    public record EnrollRequest(String learnerId, boolean hasPrerequisite) {}
    public record DropRequest(String learnerId) {}
    public record ChatRequest(String message) {}
}
