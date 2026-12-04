# Tasks — Dead-Letter Resurrection

- [x] 1. Define domain model (`DeadLetter`, `Diagnosis`, `Cause`)
  - _Requirements: 2.1_
- [x] 2. Implement `DiagnosisEngine` rules (poison, schema, timeout, duplicate)
  - _Requirements: 2.2, 2.3, 2.4, 2.5_
- [x] 3. Implement event simulator with weighted failure mix (`nextEvent` in `frontend/app.js`: ~55% healthy, rest split across poison / schema / timeout / duplicate)
  - _Requirements: 1.1, 1.2, 1.3_
- [x] 4. Implement resurrection replay with fix strategies
  - _Requirements: 3.1, 3.2, 3.3_
- [x] 5. Build graveyard UI: stream, tombstones, autopsy panel, metrics
  - _Requirements: 1.1, 2.1, 4.1_
- [x] 6. Add diagnosis engine tests
  - _Requirements: 2.2, 2.3, 2.4, 2.5_
- [ ] 7. Record demo video under 3 minutes and publish to YouTube
- [ ] 8. Publish public GitHub repo with license and `.kiro/` committed
- [ ] 9. Submit on Devpost with Kiro usage write-up
