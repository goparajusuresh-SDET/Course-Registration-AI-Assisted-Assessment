# AI-assisted engineering record

## Tool used

GitHub Copilot SDK in VS Code.

## Exact prompt and response summary

The assessment requirements were provided in the attached course-registration
brief. The implementation prompt asked for a Java 17/Maven in-memory service
for one course offering, with prerequisite-aware enrollment, duplicate
prevention, FIFO promotion, explicit results, focused tests, documentation,
and atomic state transitions.

The relevant generated approach was a small `CourseOffering` state machine
with an enrolled set, FIFO queue, duplicate-tracking set, result records, and
synchronized mutations. It proposed tests for capacity, full capacity,
duplicates, FIFO promotion, prerequisite failure, invalid/repeated drops, and
concurrent enrollment.

## Decisions and verification

| Suggestion | Decision | Reason and verification |
|---|---|---|
| Use an in-memory service for one offering | Accepted | Matches the fallback permitted by the brief; verified with Maven tests. |
| Use sets plus an `ArrayDeque` | Accepted | Provides duplicate detection and FIFO ordering; verified by state assertions and promotion tests. |
| Synchronize state-changing operations | Accepted | Makes check-and-mutate atomic within one JVM; verified by the concurrent enrollment test. |
| Reject an ineligible learner before waitlisting | Modified | This is the documented policy, so every queued learner is eligible and promotion has no invalid head to skip. |
| Add frontend, persistence, catalog, identity, or payment features | Rejected | Explicitly outside the assessment scope. |

## Files influenced

- `CourseOffering.java`, `EnrollmentResult.java`, and `DropResult.java`
- `CourseOfferingTest.java`
- `DESIGN.md`, `README.md`, and `LIMITATIONS.md`

## Actual verification evidence

Command executed:

```shell
mvn test
```

Latest result: **7 tests run, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS**.
No credentials, tokens, or sensitive project information were included.
