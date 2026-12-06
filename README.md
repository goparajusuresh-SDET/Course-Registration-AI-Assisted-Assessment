# Course Registration: Enrollment, Drop and FIFO Waitlist

Java 17 / Maven, in-memory implementation for **one course offering**. No starter
project was supplied (the provided repository was empty), so this uses the
minimal service fallback permitted by the assessment.

## Prerequisites

- JDK 17+
- Maven 3.9+

## Build, test, run

```shell
mvn package          # build and run tests
mvn test             # run the automated tests only
java -cp target/classes com.example.registration.Demo   # runnable walkthrough
```

## Usage

```java
Set<String> eligible = Set.of("alice", "bob", "carol");
CourseOffering course = new CourseOffering(1, eligible::contains);
course.enroll("alice");   // ENROLLED
course.enroll("bob");     // WAITLISTED (course full)
course.enroll("dave");    // PREREQUISITE_FAILED (never queued)
course.enroll("bob");     // ALREADY_WAITLISTED
course.drop("alice");     // DROPPED, promotedLearnerId=bob
course.drop("alice");     // NOT_ENROLLED (no state change)
```

Expected `Demo` output:

```text
alice  -> ENROLLED
bob    -> WAITLISTED
carol  -> WAITLISTED
dave   -> PREREQUISITE_FAILED
bob(2) -> ALREADY_WAITLISTED
drop alice -> DropResult[status=DROPPED, droppedLearnerId=alice, promotedLearnerId=bob, skippedLearnerIds=[]]
drop alice -> NOT_ENROLLED
waitlist   -> [carol]
```

## Assumptions (summary; details in DESIGN.md)

- Fixed capacity; one offering; one active enrollment-or-waitlist record per learner.
- Eligibility is checked via an injected `PrerequisiteChecker`.
- An ineligible learner can neither enroll nor join the waitlist.
- Eligibility is re-checked at promotion. An ineligible waitlisted learner is
  **skipped and removed from the waitlist**, then the next learner is checked.
- Every operation is atomic (`synchronized` on the offering).

## Documents

- [DESIGN.md](DESIGN.md) - design specification
- [AI_USAGE.md](AI_USAGE.md) - AI prompt/use record and verification
- [TRACEABILITY.md](TRACEABILITY.md) - acceptance criteria to code/tests
- [LIMITATIONS.md](LIMITATIONS.md) - limitations and follow-up risks
