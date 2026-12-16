# TODO

The working task list. [ROADMAP.md](ROADMAP.md) says *what and why*; this file says
*what exactly, next*. Near-term phases are broken down finely; later phases stay coarse
until their predecessor is done (breaking them down early is guesswork).

Conventions: `[ ]` open, `[x]` done. Code-level entry points are marked with `TODO`
comments in the source.

## Progress

![Project progress](docs/assets/progress.svg)

Phases weighted by estimated effort share of the whole system; a phase's percentage is
progress against its acceptance gate, not tasks ticked. (The meter above lives in
`docs/assets/progress.svg` - update its two widths and labels when the table changes.)

| Phase | Weight | Done | Weighted |
|---|---:|---:|---:|
| 0 Toolchain | 1 | 100% | 1.0 |
| 1 Transport foundations | 3 | 60% | 1.8 |
| 2 Matching core | 13 | 2% | 0.3 |
| 3 Determinism & replay | 5 | 0% | 0 |
| 4 Single-node cluster | 14 | 0% | 0 |
| 5 3-node HA | 11 | 0% | 0 |
| 6 Order entry: FIX (Java) + web (Go) | 12 | 0% | 0 |
| 7 Market data (Rust + C++) | 13 | 0% | 0 |
| 8 Ledger & settlement (Go) | 7 | 0% | 0 |
| 9 Accounts & fees (Go+Java) | 5 | 0% | 0 |
| 10 Admin & ops (Go) | 5 | 0% | 0 |
| 11 Trading UI (TS) | 5 | 0% | 0 |
| 12 Hardening & 1.0 (Rust harness) | 6 | 0% | 0 |
| **Overall** | **100** | | **~3%** |

Progress toward the Phase 5 HA milestone (phases 0-5, weight 47): **~7%**.

---

## Phase 0 - Toolchain  ✅
- [x] JDK 21 (Temurin) + Gradle toolchain pinned in `build.gradle.kts`
- [x] `./gradlew build` green; `Hello` main runs from CLI
- [x] First domain types: `Order` record, `Side` enum, `OrderStore` with idempotent
      `place` + JUnit 5 tests

## Phase 1 - Transport foundations  🔨 current
- [x] `EchoPublisher`: implement the `offer()` loop
      (`src/main/java/exchange/transport/EchoPublisher.java`)
  - [x] Branch on the long returned by `publication.offer(buffer, 0, length)`
  - [x] Map every negative code to its name: `BACK_PRESSURED`, `NOT_CONNECTED`,
        `ADMIN_ACTION`, `CLOSED`, `MAX_POSITION_EXCEEDED`
  - [x] Retry without advancing the message index on `BACK_PRESSURED` /
        `NOT_CONNECTED` / `ADMIN_ACTION`, with `BackoffIdleStrategy` between
        attempts; terminal codes exit with a reason
- [ ] `EchoSubscriber`: implement the poll loop
      (`src/main/java/exchange/transport/EchoSubscriber.java`)
  - [ ] Decode with `getStringAscii(offset)` in the `FragmentHandler`
  - [ ] Duty cycle: `subscription.poll(handler, 10)` then `idle.idle(fragments)`
- [ ] Verify all 20 messages arrive, in order, across two processes
- [ ] Verify `NOT_CONNECTED` handling by starting the publisher before the subscriber
- [ ] Measure `BusySpinIdleStrategy` vs `BackoffIdleStrategy` CPU usage; document the
      latency/CPU tradeoff
- [ ] Force `BACK_PRESSURED` (shrink term buffer or raise message rate/size) and
      verify the retry path under real back-pressure
- [ ] `docs/notes/transport.md`: offer() semantics, back-pressure handling, idle
      strategy selection

## Phase 2 - Matching core (pure Java, no I/O)
Design first, then build outward from tests.
- [ ] ADR-0003: core data structures for the order book (price levels: sorted
      structure vs array-indexed ticks; FIFO queues per level; id lookup) and the
      fixed-point number policy (longs for price/qty; no doubles, no BigDecimal on
      the hot path)
- [ ] Define the core API: submit / cancel / (later) replace; result and event types
      (accepted, rejected, resting, fill, partial fill)
- [ ] Instruments: symbol id, tick size, lot size, minimum quantity; reject orders that
      break them; one core holds many books
- [ ] Limit orders: rest in the book, price-time priority within and across levels
- [ ] Matching: marketable limit crosses the spread, walks levels, emits fills
- [ ] Market orders, incl. behavior against an empty/thin book
- [ ] Cancel by order id; reject unknown/filled ids
- [ ] Time-in-force: IOC, FOK; then post-only
- [ ] Self-trade prevention: an incoming order never trades against a resting order
      of the same account; pick the policy (cancel incoming, resting, or both) in
      ADR-0003
- [ ] Invariant checks (assertable after every operation): no crossed book, level
      qty == sum of resting orders, FIFO preserved per level
- [ ] Property-based tests: random order flow, invariants hold; matched qty
      conservation (buys filled == sells filled)
- [ ] Determinism test: same order sequence twice -> byte-identical book state
- [ ] Benchmark machine: Linux host with isolated cores, pinned threads, busy-spin;
      script its setup so every run is repeatable
- [ ] JMH benchmark module: orders/sec through submit/match/cancel mix; record
      numbers in `docs/benchmarks.md`
- [ ] Latency histograms per operation type (HdrHistogram: median, 99th, 99.9th
      percentile, max), recorded in `docs/benchmarks.md` with hardware, kernel, JVM
      version and flags
- [ ] Allocation audit: JFR or `-verbose:gc` run showing zero garbage per order in
      steady state; fix any allocation the profiler finds
- [ ] Retire `OrderStore` into (or replace it with) the real book structures

## Phase 3 - Determinism and replay
- [ ] Write `docs/DETERMINISM_RULES.md`: the full rule set (no wall-clock, no
      randomness, no iteration over unordered collections, no threads/I/O in the FSM,
      time only via input events, etc.) with the *why* for each rule
- [ ] SBE schema v1 for core commands; sbe-tool codegen wired into Gradle
      (ADR-0002)
- [ ] Input log: a file of SBE-encoded commands; record a session of core inputs to it
- [ ] Converter: LOBSTER Nasdaq order-by-order sample files (submissions, cancels,
      deletions, executions) into the input log; replay a full real day
- [ ] Replay harness: feed the log twice into two fresh cores, compare final state
      byte-for-byte
- [ ] A state-hash function for the core (used later to verify cluster replicas)

## Phase 4 - Single-node cluster
- [ ] Spike: run the aeron-samples `BasicAuctionClusteredService` as a reference
      implementation before designing our service
- [ ] Extend the SBE schema to ingress commands and egress events
- [ ] `ClusteredService` skeleton: `onStart`, `onSessionOpen/Close`,
      `onSessionMessage`, `onTimerEvent`, `onTakeSnapshot`, `onRoleChange`
- [ ] Wrap the Phase 2 core in the FSM; NEW_ORDER / CANCEL commands in, events out
- [ ] OMS layer: per-account balance check before the order reaches the book;
      reject with reason codes
- [ ] Funding: deposit and withdrawal commands; available vs held balances (hold on
      accept, release on cancel, settle on fill)
- [ ] Pre-trade risk: price bands around a reference price, maximum order size and
      notional; reject with reason codes
- [ ] Mass cancel (by account, by symbol), account kill switch, market halt and resume
- [ ] Symbols as replicated state: added and configured by command, included in
      snapshots
- [ ] `clientOrderId` idempotency across the ingress boundary
- [ ] Snapshot: serialize full core state; restore on restart; prove state-hash
      equality before/after
- [ ] End-to-end test: client submits over ingress, receives fill on egress
- [ ] Load driver (Java for now): sends orders on a fixed schedule, times each from
      its intended send time, records the order-to-acknowledgement histogram on the
      benchmark machine

## Phase 5 - 3-node high availability  ⭐ first deployable HA milestone
- [ ] 3-node local cluster config (ports, dirs) + launch/stop scripts
- [ ] Kill-the-leader script: cluster elects, keeps accepting orders; document
      observed election time
- [ ] Restart dead node: catches up via snapshot + log; state-hash matches peers
- [ ] Network chaos: partition the leader, slow a follower, drop packets (Linux
      traffic control, `tc netem`); verify convergence
- [ ] Acknowledged-order check: every order acknowledged before a leader kill exists
      after failover; client resends with the same `clientOrderId` create no
      duplicates
- [ ] Chaos test in CI (nightly): random kills under load, converged hashes
- [ ] Record a short demo (asciinema or GIF) for the README

## Phase 6+ - coarse until Phase 5 lands
Languages per tier are fixed by [ADR-0001](docs/adr/0001-language-per-tier.md), as
amended by [ADR-0002](docs/adr/0002-fix-order-entry-sbe-multicast.md): Java at the
cluster boundary and the FIX gateway, Go for stateless services, Rust on the
latency-sensitive data plane, C++ for the feed handler.
- [ ] **Order entry `[Java + Go]`:** FIX gateway on Artio in the Java edge owning
      Aeron ingress/egress: session layer (logon, heartbeats, sequence numbers,
      resend, gap fill), new order / cancel / cancel-replace / execution reports,
      cancel-on-disconnect, per-session rate limits; QuickFIX/J as the independent
      test client; stateless Go WebSocket gateway for the browser; SBE codegen for
      Go; kill-a-gateway-mid-session test; add Go toolchain + lint to CI when the
      first Go module lands
- [ ] **Market data `[Rust + C++]`:** Rust distributor publishes an order-by-order
      SBE feed over UDP multicast on A and B lines, with sequence numbers, a
      snapshot channel and a retransmission service, plus WebSocket price-level
      depth for the browser with conflation; C++ feed handler merges A and B,
      recovers from gaps, maintains the book; add Cargo and CMake to CI when the
      first crate and C++ target land
- [ ] **Ledger `[Go]`:** journal from egress -> replicated buffer -> batched Postgres
      writer in Go; reconciliation job (journal vs DB, zero drift)
- [ ] **Accounts/fees `[Go + Java]`:** account lifecycle + API keys as a Go service;
      maker/taker fees inside the deterministic Java core
- [ ] **Admin/ops `[Go]`:** halt/resume markets, kill switch, symbol management,
      metrics + dashboards, one-command docker-compose for the full stack
- [ ] **UI `[TypeScript]`:** web front-end driven only by public APIs
- [ ] **Hardening `[Rust harness]`:** Rust load generator scaling up the Phase 4
      load driver, latency harness,
      sustained load suite, security review of gateway surface, versioned 1.0
      release

## Housekeeping (anytime)
- [ ] Pick a license (leaning Apache-2.0) and add `LICENSE`
- [ ] Branch protection on `main` (CI is live)
- [ ] `docs/notes/`: engineering notes per phase, promoted into `docs/` as they mature
- [ ] Comment sweep before 0.1: promote note-to-self comments in source into
      `docs/notes/`, keep code comments spec-grade
