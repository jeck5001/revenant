# Requirements — Dead-Letter Resurrection

## Introduction

Revenant visualizes failed messages from an event pipeline as a graveyard, explains
why each message died, and lets an operator resurrect (replay) it with a fix applied.

## Requirements

### Requirement 1 — Event stream simulation

**User story:** As an on-call backend engineer, I want a live stream of pipeline
events so I can see failures happen in context.

#### Acceptance criteria

1. WHEN the console starts THEN the system SHALL stream simulated events at a
   readable pace with topic, key, and status.
2. WHEN an event fails processing THEN the system SHALL bury it in the graveyard
   with its payload, error, and timestamp preserved.
3. WHEN an event succeeds THEN the system SHALL count it in the processed metric
   without adding a tombstone.

### Requirement 2 — Autopsy diagnosis

**User story:** As an operator, I want each dead letter explained so I can decide
whether replaying it is safe.

#### Acceptance criteria

1. WHEN the operator selects a tombstone THEN the system SHALL show an autopsy
   report with cause of death, evidence, and a suggested fix.
2. WHEN the payload is malformed THEN the system SHALL classify the cause as a
   poison payload.
3. WHEN the payload version does not match the consumer schema THEN the system
   SHALL classify the cause as a schema mismatch.
4. WHEN processing exceeded the time budget THEN the system SHALL classify the
   cause as a timeout.
5. WHEN the message key was already processed THEN the system SHALL classify the
   cause as a duplicate delivery.

### Requirement 3 — Resurrection replay

**User story:** As an operator, I want to replay a dead letter with its fix applied
so recovered messages rejoin the pipeline.

#### Acceptance criteria

1. WHEN the operator resurrects a dead letter THEN the system SHALL replay it with
   the suggested fix applied and report success or renewed failure.
2. WHEN a resurrection succeeds THEN the system SHALL remove the tombstone and
   increment the resurrected metric.
3. WHEN a resurrection fails THEN the system SHALL keep the tombstone and record
   the new failure reason.

### Requirement 4 — Metrics

**User story:** As an operator, I want recovery metrics so I can prove the DLQ is
under control.

#### Acceptance criteria

1. WHEN any event is processed, buried, or resurrected THEN the system SHALL
   update the processed, buried, and resurrected counters immediately.
