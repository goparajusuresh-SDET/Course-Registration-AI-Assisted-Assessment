# Design specification

## Service boundary

`CourseOffering` is the complete boundary for one offering. It exposes
`enroll`, `drop`, and read-only state queries. There is intentionally no
catalog, identity, payment, frontend, persistence, or multi-term workflow.

## Data and invariants

The service stores a fixed `capacity`, an enrolled set, a FIFO waitlist, and a
set mirroring waitlisted IDs for O(1) duplicate detection. The following
invariants hold after every public operation:

1. `0 <= enrolled.size() <= capacity`.
2. No learner is both enrolled and waitlisted.
3. Each learner occurs at most once in either collection.
4. `waitlisted.size()` equals the queue size.
5. Every queued learner satisfied the prerequisite when entering the queue.

## Enrollment and promotion

Enrollment validates the learner ID, rejects enrolled/waitlisted duplicates,
then rejects prerequisite failure. If capacity exists, the learner is enrolled;
otherwise the learner is appended to the queue. A successful drop removes the
enrolled learner and promotes the queue head in the same synchronized
operation. The queue is therefore FIFO.

Because prerequisite failure is rejected before queue insertion, an ineligible
learner cannot become a waitlisted head. If a future persistent implementation
allows eligibility to change after queue insertion, promotion must remove
ineligible heads and continue to the next eligible learner in the same
transaction.

## Concurrency and persistence

This fallback is intentionally in-memory. Each offering synchronizes state
changes on the offering instance, making the check-and-mutate sequence atomic
for concurrent callers. A production implementation would replace the
collections with a transactional repository and enforce uniqueness and
capacity constraints in the transaction/database.

## Tradeoffs

Prerequisite eligibility is passed as a boolean because no learner or course
catalog exists in the fallback. This keeps the feature bounded and makes the
policy explicit rather than inventing unrelated integrations.
