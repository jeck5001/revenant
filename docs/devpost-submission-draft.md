# Devpost submission copy — Revenant

## Project name

Revenant — Dead-Letter Resurrection Console

## Tagline

A graveyard for dead-letter queues: autopsy every failed message, then bring it
back to life with one click.

## Category

Frankenstein

## Built with

Java, HTML, CSS, JavaScript, Kiro IDE

## Inspiration

Every event-driven system has a dead-letter queue, and every dead-letter queue
becomes a graveyard: messages that failed processing are parked there, rarely
inspected, and quietly turn into silent data loss. The usual workflow — dump
the DLQ, grep logs, guess the cause, hand-edit a replay — is slow and error
prone. Revenant asks what happens if the graveyard itself becomes the
interface: each dead message gets a tombstone, an autopsy, and a way back.

## What it does

Revenant streams simulated order, payment, and notification events through a
consumer pipeline. Messages that fail are buried in a visual graveyard, each
with its own tombstone labeled by cause of death. Clicking a tombstone opens
an autopsy report: the probable cause, the evidence behind it, and a suggested
fix. The diagnosis engine classifies five causes — duplicate delivery, poison
payload, schema mismatch, timeout, and unknown. **Resurrect** replays the
message with the fix applied (repair the payload, migrate the schema, extend
the timeout, or drop the duplicate) and shows whether it lives; unknown-cause
messages are never auto-resurrected and are flagged for manual inspection.
Live metrics track how many messages were processed, buried, and resurrected.

## How it was built

Revenant is a Frankenstein stitch of parts that do not normally meet: a
Halloween graveyard interface, a production-grade messaging-reliability
workflow, an event-stream simulator, and a rule-based autopsy engine. The same
diagnosis rules exist in two forms — a dependency-free Java engine
(`DiagnosisEngine`) with tests, and the standalone browser demo — so the demo
runs anywhere with no build step while the Java backend serves the same
console. Verified 2026-12-02: the backend compiles clean, all 7 engine
checks pass, and the server serves the console (`/`, `/app.js`,
`/styles.css`) plus diagnosed dead letters at `/api/dead-letters`.

The project is organized spec-first in `.kiro/`: requirements written in EARS
notation, a design doc mapping each requirement to a component, and tasks
that each cite the requirements they implement. Steering docs keep the domain
vocabulary (dead letter, autopsy, resurrection) and the dependency-free
constraint in context; the repo also includes v1 hook definitions in
`.kiro/hooks/` for running the diagnosis tests on save and reviewing spec
traceability. The diagnosis rules are covered by plain-Java assertion tests —
seven checks covering the five causes and the resurrection rules, all passing.

## Challenges

The same diagnosis rules had to exist twice — in the Java engine and in the
browser demo — without drifting apart: both classify the same five causes
(duplicate delivery, poison payload, schema mismatch, timeout, unknown) and
apply the same per-cause fix strategy, so a message gets the same autopsy
wherever it is examined. Resurrection also had to differ by cause instead of
blindly replaying: a duplicate is dropped, a poison payload is repaired, a
schema mismatch is migrated, a timeout gets a longer budget — and an
unknown-cause message is never auto-resurrected, only flagged for a human.
All of this had to stay dependency-free: plain `javac` for the backend and
static files for the demo, so the whole console runs anywhere with no build
step.

## What it demonstrates

Dead letters do not have to stay dead. With a cause, evidence, and a
cause-specific fix attached to every failure, a DLQ stops being a write-only
graveyard and becomes a recoverable part of the pipeline.

## What's next

Connect the autopsy engine to a real Kafka consumer group, persist autopsy
history so recurring causes surface as trends, and add bulk resurrection with
rate limiting for large-scale recovery.
