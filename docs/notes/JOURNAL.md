# Session journal

Working context that doesn't belong in ROADMAP/TODO: what happened each working
session, decisions in flight, open questions, things learned. Newest entry first.
Agents: read this at session start; append an entry at session end when anything
meaningful happened.

Format per entry: date, what was done, what's next, open questions.

---

## 2026-08-18

- **Done:** Set up session continuity: this journal, a continuity rule in
  CLAUDE.md, `AGENTS.md` symlink so all agents share one memory file.
- **State:** Phase 1 (transport) in progress, ~60%. `EchoPublisher` offer() loop
  is complete (all negative codes handled, retry with BackoffIdleStrategy).
- **Next:** `EchoSubscriber` poll loop (maintainer's TODO in
  `src/main/java/exchange/transport/EchoSubscriber.java`): decode with
  `getStringAscii(offset)` in the FragmentHandler, then the poll/idle duty cycle.
  After that: two-process verification, NOT_CONNECTED and forced back-pressure
  experiments, idle-strategy CPU measurement, `docs/notes/transport.md`.
- **Open questions:** none.

## ~2026-07 (reconstructed)

- Project skeleton, roadmap, ADR-0001 (language per tier), CI, progress meter.
- Phase 0 done: toolchain, `Order`/`Side`/`OrderStore` + JUnit 5 tests.
- `EchoPublisher` implemented by maintainer; work paused for about a month here.
