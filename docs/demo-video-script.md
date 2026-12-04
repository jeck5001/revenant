# Demo video script (< 3 minutes)

Recording note: demo events are randomly generated, so wait for the target
tombstone before clicking it, or record a longer take and trim.

- 0:00–0:25 — Show the stream and graveyard: “Every Kafka-style pipeline has
  a graveyard — the dead-letter queue, where failed messages go to be
  forgotten. This is Revenant. Watch: events stream through the pipeline, and
  when one dies, it gets a tombstone, labeled with its cause of death.”
- 0:25–0:55 — Click a SCHEMA MISMATCH tombstone: “Click a tombstone and you
  get an autopsy: the probable cause, the evidence from the payload, and a
  suggested fix. This one died because its payload is schema version 1, but
  the consumer expects version 2.”
- 0:55–1:25 — Click Resurrect: “Resurrect replays the message with the fix
  applied — migrate the schema, replay — and it lives. The metrics update in
  real time: processed, buried, resurrected.”
- 1:25–2:00 — Show another cause: “Different deaths get different
  resurrections. A poison payload gets repaired before replay. A duplicate is
  dropped, not replayed. And a message whose cause is unknown is never
  auto-resurrected — it stays flagged for a human.”
- 2:00–2:40 — Show `.kiro/`: “Revenant was built spec-first: the .kiro folder
  holds requirements in EARS notation, a design doc, and tasks that trace
  back to those requirements, plus steering docs that keep the domain
  language consistent. The same five-cause diagnosis rules run in a
  dependency-free Java engine — seven assertion checks, all passing — and in
  this standalone browser demo.”
- 2:40–3:00 — Close: “Dead letters don't have to stay dead. With a cause,
  evidence, and a fix attached to every failure, the graveyard becomes a
  recoverable part of the pipeline.”
