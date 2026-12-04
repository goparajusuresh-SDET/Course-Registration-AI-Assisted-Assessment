package com.example.registration;

/** Answers whether a learner currently satisfies the course prerequisite. */
@FunctionalInterface
public interface PrerequisiteChecker {
    boolean isSatisfiedBy(String learnerId);
}
