# Limitations and follow-up risks

- State is process-local and is lost on restart; production use requires a
  transactional persistent repository.
- Prerequisite status is supplied by the caller as a boolean. A real system
  needs an authoritative learner/course prerequisite service.
- There is no authentication or authorization because identity integration is
  outside scope.
- The service models one offering only and has no catalog, terms, cancellation
  policy, or notifications.
- The synchronized in-memory lock is sufficient for one JVM but does not
  coordinate multiple service instances.
