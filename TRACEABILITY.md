# Acceptance criteria traceability

Tests are in `CourseOfferingTest` (names abbreviated). Result: `mvn test` ran 17 tests, 0 failures.

| AC | Implementation | Tests |
|---|---|---|
| 1. Enroll when capacity remains and prerequisite met | `CourseOffering.enroll` | `givenSeatsAvailable_whenEligibleLearnerEnrolls_thenEnrolled`, `givenIneligibleLearner_whenEnrolling_thenRejectedAndNotQueued` |
| 2. Full course: eligible joins waitlist once; no duplicates | `enroll` (queue + sets) | `givenFullCourse_whenEligibleLearnerEnrolls_thenWaitlisted`, `givenEnrolledLearner_whenEnrollingAgain_...`, `givenWaitlistedLearner_whenRequestingAgain_...` |
| 3. Drop opens a seat and promotes earliest eligible | `drop` promotion loop | `givenNoWaitlist_whenEnrolledLearnerDrops_thenSeatReleased`, `givenWaitlist_whenEnrolledLearnerDrops_thenEarliestEligibleIsPromoted`, `givenWaitlist_whenMultipleDrops_thenPromotionFollowsFifoOrder` |
| 4. Ineligible learner not enrolled/promoted; policy consistent | prerequisite check in `enroll` and `drop` (skip and remove) | `givenFullCourse_whenIneligibleLearnerEnrolls_thenNotWaitlisted`, `givenWaitlistedLearnerBecameIneligible_whenSeatOpens_thenSkippedAndRemoved`, `givenAllWaitlistedLearnersIneligible_whenSeatOpens_thenNobodyPromoted` |
| 5. Invalid/duplicate drops give clear results, no corruption | `DropResult` statuses, early returns | `givenNotEnrolledLearner_whenDropping_...`, `givenDroppedLearner_whenDroppingAgain_...`, `givenInvalidRequests_whenProcessed_thenStateIsUnchanged` |
| 6. Tests: capacity, full, duplicates, FIFO, prerequisite, invalid/repeated drops, concurrency | see above | `givenManyConcurrentEnrollments_...`, `givenConcurrentDropsOfSameLearner_...`, `givenWaitlistedLearner_whenEnrolledAndWaitlistedChecked_thenNeverBoth` |
| 7. AI use recorded and verified | `AI_USAGE.md` | `mvn test` output recorded there |
