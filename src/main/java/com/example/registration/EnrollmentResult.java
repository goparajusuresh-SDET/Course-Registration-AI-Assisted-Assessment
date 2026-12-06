package com.example.registration;

public record EnrollmentResult(Status status, String learnerId) {
    public enum Status {
        ENROLLED, WAITLISTED, ALREADY_ENROLLED, ALREADY_WAITLISTED,
        PREREQUISITE_FAILED, INVALID_REQUEST
    }

    public static EnrollmentResult of(Status status, String learnerId) {
        return new EnrollmentResult(status, learnerId);
    }
}
