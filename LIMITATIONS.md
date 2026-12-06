# Limitations and follow-up risks

- State is process-local and lost on restart; production needs a transactional
  store enforcing uniqueness and capacity.
- `synchronized` protects a single JVM only; multiple instances need DB-level
  locking or constraints.
- The `PrerequisiteChecker` runs while the lock is held; a slow or re-entrant
  checker would block or deadlock operations. A real checker should be fast or
  pre-resolved.
- A skipped (ineligible) learner is removed from the waitlist and loses their
  position if they later regain eligibility; they must re-enroll.
- No authentication/authorization, notifications, or audit trail (out of scope).
- Single offering only; no catalog, terms, payments, or UI.
- No starter project was available, so the project's own conventions could not be reused.
