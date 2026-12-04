package com.example.registration;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class CourseOfferingTest {
    @Test
    void enrollsWhenCapacityIsAvailable() {
        var course = new CourseOffering(2);
        assertEquals(EnrollmentResult.Status.ENROLLED, course.enroll("alice", true).status());
        assertTrue(course.isEnrolled("alice"));
        assertEquals(1, course.enrolledCount());
    }

    @Test
    void queuesEligibleLearnerWhenFullAndPreservesFifoPromotion() {
        var course = new CourseOffering(1);
        course.enroll("alice", true);
        assertEquals(EnrollmentResult.Status.WAITLISTED, course.enroll("bob", true).status());
        assertEquals(EnrollmentResult.Status.WAITLISTED, course.enroll("carol", true).status());

        assertEquals("bob", course.drop("alice").promotedLearnerId());
        assertTrue(course.isEnrolled("bob"));
        assertTrue(course.isWaitlisted("carol"));
        assertEquals("carol", course.drop("bob").promotedLearnerId());
    }

    @Test
    void rejectsPrerequisiteFailureWithoutQueueing() {
        var course = new CourseOffering(1);
        assertEquals(EnrollmentResult.Status.PREREQUISITE_FAILED,
                course.enroll("alice", false).status());
        assertEquals(0, course.enrolledCount());
        assertEquals(0, course.waitlistedCount());
    }

    @Test
    void rejectsDuplicateWaitlistRequestWithoutAddingAnotherEntry() {
        var course = new CourseOffering(1);
        course.enroll("alice", true);
        assertEquals(EnrollmentResult.Status.WAITLISTED,
                course.enroll("bob", true).status());
        assertEquals(EnrollmentResult.Status.ALREADY_WAITLISTED,
                course.enroll("bob", true).status());
        assertEquals(1, course.waitlistedCount());
    }

    @Test
    void rejectsDuplicatesAndRepeatedDropsWithoutStateCorruption() {
        var course = new CourseOffering(1);
        assertEquals(EnrollmentResult.Status.ENROLLED, course.enroll("alice", true).status());
        assertEquals(EnrollmentResult.Status.ALREADY_ENROLLED, course.enroll("alice", true).status());
        assertEquals(DropResult.Status.DROPPED, course.drop("alice").status());
        assertEquals(DropResult.Status.NOT_ENROLLED, course.drop("alice").status());
        assertEquals(0, course.enrolledCount());
        assertEquals(0, course.waitlistedCount());
    }

    @Test
    void rejectsInvalidRequests() {
        var course = new CourseOffering(1);
        assertEquals(EnrollmentResult.Status.INVALID_REQUEST, course.enroll(" ", true).status());
        assertEquals(EnrollmentResult.Status.INVALID_REQUEST, course.enroll(null, true).status());
        assertEquals(DropResult.Status.INVALID_REQUEST, course.drop(" ").status());
    }

    @Test
    void serializesConcurrentEnrollmentAtCapacity() throws Exception {
        var course = new CourseOffering(1);
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        var first = pool.submit(() -> enrollAfterStart(course, "alice", ready, start));
        var second = pool.submit(() -> enrollAfterStart(course, "bob", ready, start));
        assertTrue(ready.await(2, TimeUnit.SECONDS));
        start.countDown();
        first.get(2, TimeUnit.SECONDS);
        second.get(2, TimeUnit.SECONDS);
        pool.shutdown();
        assertEquals(1, course.enrolledCount());
        assertEquals(1, course.waitlistedCount());
    }

    private static void enrollAfterStart(CourseOffering course, String learner,
                                          CountDownLatch ready, CountDownLatch start) {
        ready.countDown();
        try {
            start.await(2, TimeUnit.SECONDS);
            course.enroll(learner, true);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            fail(exception);
        }
    }
}
