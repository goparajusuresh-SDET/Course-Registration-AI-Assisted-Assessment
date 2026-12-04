package com.example.registration;

public record DropResult(Status status, String droppedLearnerId, String promotedLearnerId) {
    public enum Status {
        DROPPED, NOT_ENROLLED, INVALID_REQUEST
    }

    public static DropResult dropped(String learnerId, String promotedLearnerId) {
        return new DropResult(Status.DROPPED, learnerId, promotedLearnerId);
    }
}
