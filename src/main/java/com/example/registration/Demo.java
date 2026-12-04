package com.example.registration;

import java.util.Set;

/** Small runnable walkthrough of enrollment, waitlisting, and promotion. */
public final class Demo {
    private Demo() {
    }

    public static void main(String[] args) {
        Set<String> eligible = Set.of("alice", "bob", "carol");
        CourseOffering course = new CourseOffering(1, eligible::contains);

        System.out.println("alice  -> " + course.enroll("alice").status());
        System.out.println("bob    -> " + course.enroll("bob").status());
        System.out.println("carol  -> " + course.enroll("carol").status());
        System.out.println("dave   -> " + course.enroll("dave").status());
        System.out.println("bob(2) -> " + course.enroll("bob").status());
        System.out.println("drop alice -> " + course.drop("alice"));
        System.out.println("drop alice -> " + course.drop("alice").status());
        System.out.println("waitlist   -> " + course.waitlistSnapshot());
    }
}
