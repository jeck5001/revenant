# Revenant — Dead-Letter Resurrection Console

**Kiroween 2026 · Frankenstein category**

Every message queue has a graveyard: the dead-letter queue (DLQ). Messages that fail
processing land there and are usually forgotten — silent data loss with a tombstone.
Revenant stitches together an event-stream simulator, a rule-based autopsy engine, and
a one-click resurrection replay into one console that brings dead messages back to life.

## What it does

- Streams simulated order/payment/notification events through a consumer pipeline.
- Failed messages (poison payloads, schema mismatches, timeouts, duplicates) are
  buried in a visual graveyard, each with its own tombstone.
- Clicking a tombstone opens an **autopsy report**: probable cause of death, evidence
  from the payload and error, and a suggested fix.
- **Resurrect** replays the message with the fix applied and shows whether it lives.
- Live metrics track messages processed, buried, and resurrected.

## Run the demo

Open `frontend/index.html` in a browser — the demo runs fully standalone with a
built-in simulator. To run the Java backend instead:

```bash
# from the repo root (the server serves ./frontend relative to the working directory)
javac -d backend/out $(find backend/src -name '*.java')
java -cp backend/out com.revenant.DiagnosisEngineTest   # engine checks
java -cp backend/out com.revenant.RevenantServer
# then open http://localhost:8080  (API: http://localhost:8080/api/dead-letters)
```

## Kiro project artifacts

The project is organized spec-first in `.kiro/`: steering docs, the feature
spec (requirements in EARS notation, design, tasks), and v1 hook definitions
for the test and spec-review workflows. See `docs/kiro-usage.md`.

## License

MIT — see `LICENSE`.
