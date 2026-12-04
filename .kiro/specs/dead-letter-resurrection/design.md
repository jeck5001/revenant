# Design — Dead-Letter Resurrection

## Architecture

```
EventSimulator --events--> Consumer --> success -> metrics
                              |
                              +-- failure -> DeadLetterStore (graveyard)
                                                |
                                          DiagnosisEngine -> autopsy
                                                |
                                          ResurrectionService -> replay
```

The Java backend (`RevenantServer`) exposes the same flow over HTTP and serves the
static frontend. The frontend demo mirrors the diagnosis rules in JavaScript so it
also runs standalone on a static host.

## Components

- `DeadLetter` — immutable record: id, topic, key, payload, error, diedAt, attempts.
- `DiagnosisEngine` — pure function from `DeadLetter` to `Diagnosis`
  (cause, evidence, suggested fix, fix strategy). Rule order: duplicate ->
  poison payload -> schema mismatch -> timeout -> unknown.
- `EventSimulator` — generates order/payment/notification events with a weighted
  failure mix so the graveyard fills at a demo-friendly pace.
- `ResurrectionService` — applies the fix strategy (repair payload, migrate schema,
  extend timeout budget, skip duplicate) and re-runs the consumer logic.
- Frontend — stream panel, graveyard grid of tombstones, autopsy panel, metrics.

## Error handling

Unknown failures classify as `UNKNOWN` with a conservative fix ("inspect manually")
and are never auto-resurrected without operator confirmation in a real deployment;
the demo allows replay but reports renewed failure honestly.

## Testing strategy

- Unit tests cover every diagnosis rule and the resurrection outcome per cause.
- Property-style checks: for any generated dead letter, diagnosis always returns a
  non-null cause and fix; resurrecting a duplicate never double-processes.
