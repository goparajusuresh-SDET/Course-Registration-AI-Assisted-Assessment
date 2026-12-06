# Design specification

## Problem statement and scope

Implement enrollment, drop and FIFO waitlist promotion for exactly one course
offering. Out of scope: frontend, catalog, payments, identity, multi-term
registration, deployment, databases, configurable policy engines.

## Architecture

A single domain service, `CourseOffering`, owns all state and rules. Eligibility
is delegated to the `PrerequisiteChecker` interface (dependency inversion), so
the prerequisite source can be replaced without touching the rules. Outcomes are
returned as explicit result records (`EnrollmentResult`, `DropResult`); no
exceptions are used for expected business outcomes. No starter project existed,
so persistence is an in-memory store inside the service.

## Data model

| Field | Type | Purpose |
|---|---|---|
| `capacity` | int (>0) | fixed seat count |
| `enrolled` | `LinkedHashSet<String>` | active enrollments |
| `waitlist` | `ArrayDeque<String>` | FIFO order of eligible learners |
| `waitlisted` | `HashSet<String>` | O(1) duplicate check mirroring the queue |

## Service API

- `enroll(learnerId)` -> `ENROLLED | WAITLISTED | ALREADY_ENROLLED | ALREADY_WAITLISTED | PREREQUISITE_FAILED | INVALID_REQUEST`
- `drop(learnerId)` -> `DROPPED (+promotedLearnerId, skippedLearnerIds) | NOT_ENROLLED | INVALID_REQUEST`
- Read-only: `enrolledCount`, `waitlistedCount`, `isEnrolled`, `isWaitlisted`, `waitlistSnapshot`

## Assumptions and policy

1. Fixed capacity; one offering.
2. A learner has at most one active record (enrolled or waitlisted).
3. A learner must satisfy the prerequisite to enroll **or** join the waitlist;
   an ineligible learner is rejected and never queued.
4. Eligibility is re-evaluated at promotion time. A waitlisted learner who has
   become ineligible is **skipped and removed** from the waitlist (not retained),
   and the next learner in FIFO order is checked. If none qualifies, the seat
   stays open.
5. A drop immediately triggers promotion.

## Workflows

Enroll: validate id -> already enrolled? -> already waitlisted? -> prerequisite?
-> seat free ? enroll : append to waitlist.

Drop: validate id -> not enrolled? reject (no change) -> remove learner ->
loop: poll waitlist head; if eligible enroll and stop, else record as skipped
and continue until the queue is empty.

## Invariants

1. `enrolled.size() <= capacity`.
2. No duplicate enrollment or waitlist entries.
3. No learner is both enrolled and waitlisted.
4. Only eligible learners are enrolled or promoted.
5. A successful drop releases exactly one seat; a promotion consumes exactly one.
6. Failed/invalid operations do not mutate state.
7. Waitlist order is arrival order (FIFO) among eligible learners.

## Concurrency and persistence

All public methods are `synchronized` on the offering, making each
check-then-mutate sequence (including the whole promotion loop) atomic within one
JVM. State is in-memory and lost on restart. A production version would use a
transactional store enforcing unique (learner, offering) and capacity constraints
in the transaction. The prerequisite checker is invoked while holding the lock,
so it must be fast and must not call back into the offering.

## Error handling

Expected failures are result statuses; null/blank ids give `INVALID_REQUEST`.
Constructor arguments are validated (capacity > 0, checker non-null).

## Trade-offs

Simple `synchronized` over finer-grained locking: correctness and clarity matter
more than throughput for a single offering. Skipped learners are removed rather
than retained, avoiding a permanently stuck queue head at the cost of losing
their queue position if they later regain eligibility.
