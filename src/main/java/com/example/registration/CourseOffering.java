package com.example.registration;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Thread-safe state machine for one course offering.
 *
 * <p>Prerequisite eligibility is supplied at enrollment time. An ineligible
 * learner is rejected and never enters the waitlist, so every queued learner
 * is eligible and FIFO promotion needs no policy exception.</p>
 */
public final class CourseOffering {
    private final int capacity;
    private final Set<String> enrolled = new HashSet<>();
    private final ArrayDeque<String> waitlist = new ArrayDeque<>();
    private final Set<String> waitlisted = new HashSet<>();

    public CourseOffering(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    public synchronized EnrollmentResult enroll(String learnerId, boolean prerequisiteSatisfied) {
        if (isBlank(learnerId)) {
            return EnrollmentResult.of(EnrollmentResult.Status.INVALID_REQUEST, learnerId);
        }
        if (enrolled.contains(learnerId)) {
            return EnrollmentResult.of(EnrollmentResult.Status.ALREADY_ENROLLED, learnerId);
        }
        if (waitlisted.contains(learnerId)) {
            return EnrollmentResult.of(EnrollmentResult.Status.ALREADY_WAITLISTED, learnerId);
        }
        if (!prerequisiteSatisfied) {
            return EnrollmentResult.of(EnrollmentResult.Status.PREREQUISITE_FAILED, learnerId);
        }
        if (enrolled.size() < capacity) {
            enrolled.add(learnerId);
            return EnrollmentResult.of(EnrollmentResult.Status.ENROLLED, learnerId);
        }
        waitlist.addLast(learnerId);
        waitlisted.add(learnerId);
        return EnrollmentResult.of(EnrollmentResult.Status.WAITLISTED, learnerId);
    }

    public synchronized DropResult drop(String learnerId) {
        if (isBlank(learnerId)) {
            return new DropResult(DropResult.Status.INVALID_REQUEST, learnerId, null);
        }
        if (!enrolled.remove(learnerId)) {
            return new DropResult(DropResult.Status.NOT_ENROLLED, learnerId, null);
        }
        String promoted = waitlist.pollFirst();
        if (promoted != null) {
            waitlisted.remove(promoted);
            enrolled.add(promoted);
        }
        return DropResult.dropped(learnerId, promoted);
    }

    public synchronized int enrolledCount() {
        return enrolled.size();
    }

    public synchronized int waitlistedCount() {
        return waitlist.size();
    }

    public synchronized boolean isEnrolled(String learnerId) {
        return enrolled.contains(learnerId);
    }

    public synchronized boolean isWaitlisted(String learnerId) {
        return waitlisted.contains(learnerId);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
