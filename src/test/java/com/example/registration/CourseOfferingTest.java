package com.example.registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static com.example.registration.DropResult.Status.DROPPED;
import static com.example.registration.DropResult.Status.INVALID_REQUEST;
import static com.example.registration.DropResult.Status.NOT_ENROLLED;
import static com.example.registration.EnrollmentResult.Status.ALREADY_ENROLLED;
import static com.example.registration.EnrollmentResult.Status.ALREADY_WAITLISTED;
import static com.example.registration.EnrollmentResult.Status.ENROLLED;
import static com.example.registration.EnrollmentResult.Status.PREREQUISITE_FAILED;
import static com.example.registration.EnrollmentResult.Status.WAITLISTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseOfferingTest {
    private Set<String> ineligible;

    @BeforeEach
    void setUp() {
        ineligible = new HashSet<>();
    }

    private CourseOffering course(int capacity) {
        return new CourseOffering(capacity, learner -> !ineligible.contains(learner));
    }

    @Test
    void givenSeatsAvailable_whenEligibleLearnerEnrolls_thenEnrolled() {
        var course = course(2);

        assertEquals(ENROLLED, course.enroll("alice").status());

        assertTrue(course.isEnrolled("alice"));
        assertEquals(1, course.enrolledCount());
        assertEquals(0, course.waitlistedCount());
    }

    @Test
    void givenIneligibleLearner_whenEnrolling_thenRejectedAndNotQueued() {
        var course = course(1);
        ineligible.add("alice");

        assertEquals(PREREQUISITE_FAILED, course.enroll("alice").status());

        assertFalse(course.isEnrolled("alice"));
        assertFalse(course.isWaitlisted("alice"));
    }

    @Test
    void givenFullCourse_whenIneligibleLearnerEnrolls_thenNotWaitlisted() {
        var course = course(1);
        course.enroll("alice");
        ineligible.add("bob");

        assertEquals(PREREQUISITE_FAILED, course.enroll("bob").status());

        assertEquals(0, course.waitlistedCount());
    }

    @Test
    void givenFullCourse_whenEligibleLearnerEnrolls_thenWaitlisted() {
        var course = course(1);
        course.enroll("alice");

        assertEquals(WAITLISTED, course.enroll("bob").status());

        assertTrue(course.isWaitlisted("bob"));
        assertFalse(course.isEnrolled("bob"));
        assertEquals(1, course.enrolledCount());
    }

    @Test
    void givenEnrolledLearner_whenEnrollingAgain_thenNoDuplicateRecord() {
        var course = course(2);
        course.enroll("alice");

        assertEquals(ALREADY_ENROLLED, course.enroll("alice").status());

        assertEquals(1, course.enrolledCount());
        assertEquals(0, course.waitlistedCount());
    }

    @Test
    void givenWaitlistedLearner_whenRequestingAgain_thenNoDuplicateWaitlistEntry() {
        var course = course(1);
        course.enroll("alice");
        course.enroll("bob");

        assertEquals(ALREADY_WAITLISTED, course.enroll("bob").status());

        assertEquals(List.of("bob"), course.waitlistSnapshot());
    }

    @Test
    void givenWaitlistedLearner_whenEnrolledAndWaitlistedChecked_thenNeverBoth() {
        var course = course(1);
        course.enroll("alice");
        course.enroll("bob");
        course.drop("alice");

        assertTrue(course.isEnrolled("bob"));
        assertFalse(course.isWaitlisted("bob"));
    }

    @Test
    void givenNoWaitlist_whenEnrolledLearnerDrops_thenSeatReleased() {
        var course = course(1);
        course.enroll("alice");

        var result = course.drop("alice");

        assertEquals(DROPPED, result.status());
        assertNull(result.promotedLearnerId());
        assertEquals(0, course.enrolledCount());
        assertEquals(ENROLLED, course.enroll("bob").status());
    }

    @Test
    void givenWaitlist_whenEnrolledLearnerDrops_thenEarliestEligibleIsPromoted() {
        var course = course(1);
        course.enroll("alice");
        course.enroll("bob");
        course.enroll("carol");

        var result = course.drop("alice");

        assertEquals("bob", result.promotedLearnerId());
        assertTrue(course.isEnrolled("bob"));
        assertEquals(List.of("carol"), course.waitlistSnapshot());
        assertEquals(1, course.enrolledCount());
    }

    @Test
    void givenWaitlist_whenMultipleDrops_thenPromotionFollowsFifoOrder() {
        var course = course(1);
        course.enroll("alice");
        course.enroll("bob");
        course.enroll("carol");
        course.enroll("dave");

        assertEquals("bob", course.drop("alice").promotedLearnerId());
        assertEquals("carol", course.drop("bob").promotedLearnerId());
        assertEquals("dave", course.drop("carol").promotedLearnerId());
        assertEquals(0, course.waitlistedCount());
    }

    @Test
    void givenWaitlistedLearnerBecameIneligible_whenSeatOpens_thenSkippedAndRemoved() {
        var course = course(1);
        course.enroll("alice");
        course.enroll("bob");
        course.enroll("carol");
        ineligible.add("bob");

        var result = course.drop("alice");

        assertEquals("carol", result.promotedLearnerId());
        assertEquals(List.of("bob"), result.skippedLearnerIds());
        assertFalse(course.isWaitlisted("bob"));
        assertFalse(course.isEnrolled("bob"));
        assertEquals(0, course.waitlistedCount());
    }

    @Test
    void givenAllWaitlistedLearnersIneligible_whenSeatOpens_thenNobodyPromoted() {
        var course = course(1);
        course.enroll("alice");
        course.enroll("bob");
        course.enroll("carol");
        ineligible.add("bob");
        ineligible.add("carol");

        var result = course.drop("alice");

        assertNull(result.promotedLearnerId());
        assertEquals(List.of("bob", "carol"), result.skippedLearnerIds());
        assertEquals(0, course.enrolledCount());
        assertEquals(0, course.waitlistedCount());
    }

    @Test
    void givenNotEnrolledLearner_whenDropping_thenClearFailureAndStateUnchanged() {
        var course = course(1);
        course.enroll("alice");
        course.enroll("bob");

        var result = course.drop("bob");

        assertEquals(NOT_ENROLLED, result.status());
        assertEquals(1, course.enrolledCount());
        assertEquals(List.of("bob"), course.waitlistSnapshot());
    }

    @Test
    void givenDroppedLearner_whenDroppingAgain_thenNoSecondSeatReleasedOrPromotion() {
        var course = course(1);
        course.enroll("alice");
        course.enroll("bob");
        course.enroll("carol");
        course.drop("alice");

        var repeated = course.drop("alice");

        assertEquals(NOT_ENROLLED, repeated.status());
        assertNull(repeated.promotedLearnerId());
        assertTrue(course.isEnrolled("bob"));
        assertEquals(1, course.enrolledCount());
        assertEquals(List.of("carol"), course.waitlistSnapshot());
    }

    @Test
    void givenInvalidRequests_whenProcessed_thenStateIsUnchanged() {
        var course = course(1);
        course.enroll("alice");

        assertEquals(EnrollmentResult.Status.INVALID_REQUEST, course.enroll(" ").status());
        assertEquals(EnrollmentResult.Status.INVALID_REQUEST, course.enroll(null).status());
        assertEquals(INVALID_REQUEST, course.drop(" ").status());
        assertEquals(INVALID_REQUEST, course.drop(null).status());

        assertEquals(1, course.enrolledCount());
        assertEquals(0, course.waitlistedCount());
    }

    @Test
    void givenManyConcurrentEnrollments_whenCapacityIsLimited_thenNeverExceedsCapacity() throws Exception {
        int capacity = 5;
        int learners = 50;
        var course = course(capacity);
        var start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(16);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < learners; i++) {
            String id = "learner-" + i;
            futures.add(pool.submit(() -> {
                start.await();
                course.enroll(id);
                return null;
            }));
        }
        start.countDown();
        for (Future<?> future : futures) {
            future.get(5, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertEquals(capacity, course.enrolledCount());
        assertEquals(learners - capacity, course.waitlistedCount());
    }

    @Test
    void givenConcurrentDropsOfSameLearner_whenRaced_thenExactlyOnePromotion() throws Exception {
        var course = course(1);
        course.enroll("alice");
        course.enroll("bob");
        course.enroll("carol");
        var start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Future<DropResult>> futures = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                return course.drop("alice");
            }));
        }
        start.countDown();
        int dropped = 0;
        for (Future<DropResult> future : futures) {
            if (future.get(5, TimeUnit.SECONDS).status() == DROPPED) {
                dropped++;
            }
        }
        pool.shutdown();

        assertEquals(1, dropped);
        assertEquals(1, course.enrolledCount());
        assertEquals(List.of("carol"), course.waitlistSnapshot());
    }
}
