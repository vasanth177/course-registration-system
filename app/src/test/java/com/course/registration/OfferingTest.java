package com.course.registration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class OfferingTest {
    @Test void availableCapacityEnrollsEligibleLearner() {
        Offering offering = new Offering("CS101", 2);
        assertEquals(Offering.Status.ENROLLED, offering.enroll("learner-a", true).status());
    }

    @Test void fullCapacityAddsEligibleLearnerOnce() {
        Offering offering = new Offering("CS101", 1);
        offering.enroll("learner-a", true);
        assertEquals(Offering.Status.WAITLISTED, offering.enroll("learner-b", true).status());
        assertEquals(Offering.Status.ALREADY_WAITLISTED, offering.enroll("learner-b", true).status());
        assertEquals(1, offering.waitlistLearnerIds().size());
    }

    @Test void duplicateEnrollmentDoesNotCreateDuplicateRecord() {
        Offering offering = new Offering("CS101", 2);
        offering.enroll("learner-a", true);
        assertEquals(Offering.Status.ALREADY_ENROLLED, offering.enroll("learner-a", true).status());
        assertEquals(1, offering.enrolledLearners().size());
    }

    @Test void dropPromotesEarliestEligibleInFifoOrder() {
        Offering offering = new Offering("CS101", 1);
        offering.enroll("learner-a", true);
        offering.enroll("learner-b", true);
        offering.enroll("learner-c", true);
        Offering.Result drop = offering.drop("learner-a");
        assertEquals(java.util.List.of("learner-b"), drop.promoted());
        assertTrue(offering.enrolledLearners().contains("learner-b"));
    }

    @Test void prerequisiteFailureIsRejectedWithAvailableCapacity() {
        Offering offering = new Offering("CS101", 1);
        assertEquals(Offering.Status.NOT_ELIGIBLE, offering.enroll("learner-a", false).status());
        assertTrue(offering.enrolledLearners().isEmpty());
        assertTrue(offering.waitlistLearnerIds().isEmpty());
    }

    @Test void ineligibleWaitlistLearnerIsRetainedAndSkipped() {
        Offering offering = new Offering("CS101", 1);
        offering.enroll("learner-a", true);
        offering.enroll("learner-b", false);
        offering.enroll("learner-c", true);
        Offering.Result drop = offering.drop("learner-a");
        assertEquals(java.util.List.of("learner-c"), drop.promoted());
        assertEquals(java.util.List.of("learner-b"), offering.waitlistLearnerIds());
    }

    @Test void repeatedAndUnknownDropsAreClearAndNonMutating() {
        Offering offering = new Offering("CS101", 1);
        offering.enroll("learner-a", true);
        assertEquals(Offering.Status.NOT_ENROLLED, offering.drop("learner-x").status());
        assertEquals(Offering.Status.DROPPED, offering.drop("learner-a").status());
        assertEquals(Offering.Status.NOT_ENROLLED, offering.drop("learner-a").status());
    }

    @Test void concurrentEnrollmentsRespectCapacity() throws Exception {
        Offering offering = new Offering("CS101", 2);
        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        java.util.List<Future<Offering.Result>> futures = IntStream.range(0, 20)
            .mapToObj(i -> pool.submit(() -> {
                start.await();
                return offering.enroll("learner-" + i, true);
            })).toList();
        start.countDown();
        for (Future<Offering.Result> future : futures) future.get();
        pool.shutdown();
        assertEquals(2, offering.enrolledLearners().size());
        assertTrue(offering.enrolledLearners().size() <= offering.capacity());
    }
}
