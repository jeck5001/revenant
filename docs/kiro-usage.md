# Kiro project artifacts

Revenant is organized spec-first in `.kiro/`:

- **Specs**: `.kiro/specs/dead-letter-resurrection/` contains requirements in
  EARS notation, a design doc mapping requirements to components, and tasks
  that cite the requirements they implement.
- **Steering**: `.kiro/steering/` keeps the domain vocabulary (dead letter,
  autopsy, resurrection), project structure, and the dependency-free Java
  constraint in context.
- **Hooks**: `.kiro/hooks/` contains v1 hook definitions for running the
  diagnosis tests after backend Java saves and reviewing spec traceability
  after spec saves.
- **Tests**: The diagnosis rules are covered by plain-Java assertion tests in
  `DiagnosisEngineTest` — seven checks covering the five causes and the
  resurrection rules.
