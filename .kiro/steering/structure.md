# Structure

- `backend/src/main/java/com/revenant/` — domain (`DeadLetter`, `DiagnosisEngine`),
  simulation (`EventSimulator`), HTTP layer (`RevenantServer`).
- `backend/src/test/java/com/revenant/` — assertion tests for the diagnosis engine.
- `frontend/` — static demo (`index.html`, `styles.css`, `app.js`).
- `docs/` — Kiro usage write-up, demo video script, submission checklist.
- `.kiro/specs/` — one folder per feature; requirements use EARS notation.
- Naming: domain classes use graveyard vocabulary (bury, autopsy, resurrect) only
  at the UI layer; backend code uses precise messaging terms (dead letter, replay).
