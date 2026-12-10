package com.course.registration;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class CourseWaitlistAgentTest {
    @Test void agentExecutesAndRecordsCommands() {
        CourseWaitlistAgent agent = new CourseWaitlistAgent(new Offering("CS101", 1));
        assertEquals("ENROLLED", agent.handle(new CourseWaitlistAgent.Enroll("a", true)).status());
        assertEquals("WAITLISTED", agent.handle(new CourseWaitlistAgent.Enroll("b", true)).status());
        assertEquals("ALREADY_WAITLISTED", agent.handle(new CourseWaitlistAgent.Enroll("b", true)).status());
        assertEquals(3, agent.executionHistory().size());
    }

    @Test void agentDropPromotesEarliestEligibleLearner() {
        Offering offering = new Offering("CS101", 1);
        CourseWaitlistAgent agent = new CourseWaitlistAgent(offering);
        agent.handle(new CourseWaitlistAgent.Enroll("a", true));
        agent.handle(new CourseWaitlistAgent.Enroll("b", false));
        agent.handle(new CourseWaitlistAgent.Enroll("c", true));
        CourseWaitlistAgent.AgentResult result = agent.handle(new CourseWaitlistAgent.Drop("a"));
        assertEquals(java.util.List.of("c"), result.promoted());
        assertEquals(java.util.List.of("b"), offering.waitlistLearnerIds());
    }

    @Test void snapshotAndHistoryAreImmutableCopies() {
        CourseWaitlistAgent agent = new CourseWaitlistAgent(new Offering("CS101", 1));
        agent.handle(new CourseWaitlistAgent.Enroll("a", true));
        CourseWaitlistAgent.AgentSnapshot snapshot = agent.snapshot();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.history().clear());
    }
}
