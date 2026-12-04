package com.example.registration;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Thread-safe state machine for one course offering.
 *
 * <p>Policy: an ineligible learner cannot enroll or join the waitlist. If a
 * waitlisted learner becomes ineligible before a seat opens, promotion skips
 * that learner, removes them from the waitlist, and continues with the next
 * learner in FIFO order.</p>
 */
public final class CourseOffering {
    private final int capacity;
    private final PrerequisiteChecker prerequisites;
    private final Set<String> enrolled = new LinkedHashSet<>();
    private final ArrayDeque<String> waitlist = new ArrayDeque<>();
    private final Set<String> waitlisted = new HashSet<>();

    public CourseOffering(int capacity, PrerequisiteChecker prerequisites) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        this.prerequisites = Objects.requireNonNull(prerequisites, "prerequisites");
    }

    public synchronized EnrollmentResult enroll(String learnerId) {
        if (isBlank(learnerId)) {
            return EnrollmentResult.of(EnrollmentResult.Status.INVALID_REQUEST, learnerId);
        }
        if (enrolled.contains(learnerId)) {
            return EnrollmentResult.of(EnrollmentResult.Status.ALREADY_ENROLLED, learnerId);
        }
        if (waitlisted.contains(learnerId)) {
            return EnrollmentResult.of(EnrollmentResult.Status.ALREADY_WAITLISTED, learnerId);
        }
        if (!prerequisites.isSatisfiedBy(learnerId)) {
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
            return DropResult.rejected(DropResult.Status.INVALID_REQUEST, learnerId);
        }
        if (!enrolled.remove(learnerId)) {
            return DropResult.rejected(DropResult.Status.NOT_ENROLLED, learnerId);
        }
        List<String> skipped = new ArrayList<>();
        String promoted = null;
        while (promoted == null && !waitlist.isEmpty()) {
            String candidate = waitlist.pollFirst();
            waitlisted.remove(candidate);
            if (prerequisites.isSatisfiedBy(candidate)) {
                enrolled.add(candidate);
                promoted = candidate;
            } else {
                skipped.add(candidate);
            }
        }
        return new DropResult(DropResult.Status.DROPPED, learnerId, promoted, List.copyOf(skipped));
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

    public synchronized List<String> waitlistSnapshot() {
        return List.copyOf(waitlist);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
