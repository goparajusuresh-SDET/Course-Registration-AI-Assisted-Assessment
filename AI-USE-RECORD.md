# AI prompt and use record

AI was used as an engineering assistant; the implementation was independently
reviewed and verified with automated tests.

## Prompt used

> Implement the bounded course-registration assessment in Java using the
> permitted in-memory fallback: one course offering, fixed capacity,
> prerequisite-aware enrollment, duplicate protection, FIFO waitlist
> promotion on drop, explicit invalid/repeated-drop results, focused tests,
> and thread-safe state transitions. Keep the scope limited and document
> assumptions, design, setup, limitations, and AI use.

## Relevant response summary

The generated approach proposed a small `CourseOffering` state machine with an
enrolled set, FIFO queue, duplicate-tracking set, explicit result records, and
`synchronized` state transitions. It also proposed tests for capacity, full
capacity, duplicates, FIFO promotion, prerequisite failure, invalid/repeated
drops, and concurrent enrollment.

## Review decisions

- **Accepted:** the service boundary, explicit result statuses, fixed-capacity
  in-memory model, FIFO queue, and synchronized mutation approach.
- **Edited:** prerequisite policy was made explicit: ineligible learners are
  rejected and never waitlisted, so promotion never needs to skip an
  ineligible queue head. Documentation was written to match the code.
- **Rejected:** frontend, persistence, catalog, identity, payments, and
  configurable policy-engine suggestions because they violate the assessment
  scope.

## Verification evidence

The implementation was independently checked against each acceptance criterion
and covered by `CourseOfferingTest`. The test suite verifies available and full
capacity, duplicate enrollment, FIFO promotion, prerequisite failure,
invalid/repeated drops, and concurrent capacity protection. The verification
command is `mvn test`; its result is reported in the submission response.
