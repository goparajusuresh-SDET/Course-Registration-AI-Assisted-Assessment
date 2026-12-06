# AI-assisted engineering record

## Tool

GitHub Copilot (AI assistant in VS Code). No credentials or sensitive data were included in prompts.

## Prompts submitted (in order)

1. "Hi, I have an AI assessment can you read the attachment..." with the assessment PDF attached.
2. Starter-repo and workspace questions; the supplied starter repository was empty, so the
   permitted in-memory Java fallback was chosen (language: Java).
3. A detailed engineering brief (role, requirements, 16 required test scenarios,
   DESIGN.md / AI_USAGE.md / README.md requirements) pasted by the candidate.
4. "Can you read the course-registration assessment pdf again and make sure it should cover all
   the AC and scope."

## AI suggestions and decisions

| Suggestion / output | Decision | Reason | Verification |
|---|---|---|---|
| In-memory single-offering service, sets + `ArrayDeque`, result records | Accepted | Matches the fallback allowed by the brief | Unit tests assert results and state |
| `synchronized` methods for atomic check-and-mutate | Accepted | Simple, correct for one JVM | Concurrent enroll and concurrent same-learner drop tests |
| First version: eligibility passed as a boolean at enroll time, no re-check at promotion | **Rejected after review** | Did not implement the "skip and remove ineligible waitlisted learner" policy or promotion eligibility check required by the brief/AC3-4 | Replaced by injected `PrerequisiteChecker`, re-checked in `drop`; tests for skip, skip-then-promote, all-ineligible |
| Suggestions to add frontend/persistence/catalog/policy engine | Rejected | Out of scope | n/a |
| README/DESIGN/TRACEABILITY drafts | Modified | Rewritten to match the final code (stale file names and policy text corrected; duplicate `AI-USE-RECORD.md` removed) | Manual review against code |

Files influenced by AI: all files under `src/`, `pom.xml`, `README.md`, `DESIGN.md`,
`TRACEABILITY.md`, `LIMITATIONS.md`, `AI_USAGE.md`.

## Independent review notes

- Reviewer pass found the promotion-eligibility gap above (fixed).
- Checked: prerequisite checker runs under the lock (documented); duplicate and
  repeated-drop paths do not mutate state; promotion loop terminates.

## Commands and actual results

```shell
mvn test
```

Result (this machine, Java 17+ / Maven): `Tests run: 17, Failures: 0, Errors: 0, Skipped: 0 - BUILD SUCCESS`.

```shell
java -cp target/classes com.example.registration.Demo
```

Produced the output shown in README.md.

Not verified: behavior across multiple JVMs or with a persistent store (not implemented).
Push to GitHub was blocked by a 403 permission error for the configured account at the time of writing.
