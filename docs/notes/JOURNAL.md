# Session journal

Working context that doesn't belong in ROADMAP/TODO: what happened each working
session, decisions in flight, open questions, things learned. Newest entry first.
Agents: read this at session start; append an entry at session end when anything
meaningful happened.

Format per entry: date, what was done, what's next, open questions.

---

## 2026-12-16

- **Done:** Roadmap review. ADR-0002 records: FIX order entry on Artio in the Java
  edge (QuickFIX/J as test client), Go keeps only the WebSocket gateway, gRPC and
  protobuf dropped, SBE from the first wire message (Phase 3 input log), order-by-order
  SBE multicast feed on A and B lines, C++ feed handler. Added to phases: latency
  histograms and a defined benchmark machine from Phase 2, instruments and self-trade
  prevention (2), LOBSTER real-flow converter (3), funding, pre-trade risk, mass cancel,
  kill switch, halt, symbols as state, load driver (4), network chaos and the
  acknowledged-order check (5). Progress weights re-estimated; overall still ~3%.
- **State:** unchanged in code. Phase 1 ~60%.
- **Next:** `EchoSubscriber` poll loop, then the rest of Phase 1.
- **Open questions:** cancel/replace priority rule; Phase 2 numeric latency target;
  which parts agents may implement (the maintainer allows agent-built non-core parts
  such as UI and admin, which conflicts with the authorship policy in CLAUDE.md and
  the README).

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
