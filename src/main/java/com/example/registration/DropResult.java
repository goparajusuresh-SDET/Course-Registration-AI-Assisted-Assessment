package com.example.registration;

import java.util.List;

/**
 * Outcome of a drop request.
 *
 * @param skippedLearnerIds waitlisted learners removed during promotion because
 *                          they no longer satisfied the prerequisite
 */
public record DropResult(Status status, String droppedLearnerId, String promotedLearnerId,
                         List<String> skippedLearnerIds) {
    public enum Status {
        DROPPED, NOT_ENROLLED, INVALID_REQUEST
    }

    public static DropResult rejected(Status status, String learnerId) {
        return new DropResult(status, learnerId, null, List.of());
    }
}
