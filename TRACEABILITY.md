# Acceptance criteria traceability

| Requirement | Implementation | Test/evidence |
|---|---|---|
| Enroll with capacity and prerequisite | `CourseOffering.enroll` | `enrollsWhenCapacityIsAvailable`, `rejectsPrerequisiteFailureWithoutQueueing` |
| Waitlist eligible learner when full | `enroll` appends to `ArrayDeque` | `queuesEligibleLearnerWhenFullAndPreservesFifoPromotion` |
| No duplicate enrollment or waitlist records | enrolled/waitlisted sets | `rejectsDuplicatesAndRepeatedDropsWithoutStateCorruption`, `rejectsDuplicateWaitlistRequestWithoutAddingAnotherEntry` |
| Drop releases a seat and promotes FIFO | synchronized `drop` | `queuesEligibleLearnerWhenFullAndPreservesFifoPromotion` |
| Ineligible learners are not enrolled or promoted | prerequisite failure is rejected before queueing | `rejectsPrerequisiteFailureWithoutQueueing` |
| Invalid and repeated drops are explicit and state-safe | `DropResult` statuses and no mutation | `rejectsDuplicatesAndRepeatedDropsWithoutStateCorruption`, `rejectsInvalidRequests` |
| Capacity is safe under concurrent requests | synchronized check-and-mutate | `serializesConcurrentEnrollmentAtCapacity` |
| Required design and AI evidence | `DESIGN.md`, `AI_USAGE.md` | Documentation review; `mvn test` result recorded in `AI_USAGE.md` |
