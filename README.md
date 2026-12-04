# Course Registration: AI-Assisted Assessment

This repository implements the permitted minimal fallback for one course offering:
enrollment, dropping, and FIFO waitlist promotion using an in-memory Java service.

## Requirements

- Java 17+
- Maven 3.9+

Run the focused automated tests with:

```shell
mvn test
```

Build the project without running tests with:

```shell
mvn package -DskipTests
```

This fallback is a service component rather than a standalone server or CLI.
Construct `CourseOffering` in Java and call `enroll(learnerId, true/false)` and
`drop(learnerId)`; the returned result records contain the operation status and
promotion details.

## Behavior and assumptions

- A positive fixed capacity is provided when `CourseOffering` is created.
- A learner must satisfy the prerequisite supplied to `enroll`.
- A prerequisite failure is rejected immediately and is never placed on the waitlist.
- A learner can be enrolled or waitlisted only once.
- When full, eligible learners join the tail of the FIFO queue.
- Dropping an enrolled learner atomically promotes the queue head. Because
  ineligible learners never enter the queue, the queue contains only eligible
  learners.
- Invalid learner IDs and repeated drops return explicit result statuses and do
  not mutate state.
- All state-changing operations are synchronized on the offering, preserving
  capacity and membership invariants for concurrent callers.

## Deliverables

- [Design specification](DESIGN.md)
- [AI prompt and use record](AI_USAGE.md)
- [Acceptance traceability](TRACEABILITY.md)
- [Limitations and follow-up risks](LIMITATIONS.md)
