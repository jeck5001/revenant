# Product

Revenant is a dead-letter queue (DLQ) resurrection console for backend engineers
who run Kafka-style event pipelines. Dead messages are normally buried in a DLQ and
forgotten; Revenant makes them visible, diagnosable, and replayable.

Target user: a backend developer on call who needs to answer "why did this message
die, and can I safely replay it?" in under a minute.

Core loop: stream events -> failures get buried -> autopsy explains the cause ->
one-click resurrection replays with a fix -> metrics prove recovery.

Non-goals for the hackathon build: real Kafka cluster management, multi-tenant
auth, persistent storage beyond in-memory state.
