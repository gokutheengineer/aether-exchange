# TODO

Next tasks. Phases and gates are in [ROADMAP.md](ROADMAP.md); later phases are broken
down when their predecessor lands.

Every task ends with `make check` green for the module it touches, in any language. Slice
work into steps that each build, lint and pass tests, even when the code is nearly empty.

## Progress

Weight is the estimated effort share; Done is progress against the phase gate. When the
table changes, update `docs/assets/progress.svg`.

| Phase | Weight | Done | Weighted |
|---|---:|---:|---:|
| 0 Toolchains | 2 | 40% | 0.8 |
| 1 Transport foundations | 3 | 30% | 0.9 |
| 2 Platform foundation | 6 | 2% | 0.1 |
| 3 Matching core | 13 | 0% | 0 |
| 4 Determinism and replay | 5 | 0% | 0 |
| 5 Single-node cluster | 12 | 0% | 0 |
| 6 Three-node high availability | 9 | 0% | 0 |
| 7 Order entry | 7 | 0% | 0 |
| 8 Market data and feed handler | 10 | 0% | 0 |
| 9 Market-making client | 4 | 0% | 0 |
| 10 Index price | 3 | 0% | 0 |
| 11 Read replicas | 4 | 0% | 0 |
| 12 Ledger | 5 | 0% | 0 |
| 13 Funding, accounts, fees | 5 | 0% | 0 |
| 14 Admin and operations | 3 | 0% | 0 |
| 15 Web interface | 3 | 0% | 0 |
| 16 Hardening and 1.0 | 6 | 0% | 0 |
| **Overall** | **100** | | **~2%** |

Next milestone, platform ready (phases 0-2, weight 11): **~17%**. Milestones are listed in
[ROADMAP.md](ROADMAP.md); the second bar always tracks the next one.

---

## Phase 0 - Toolchains
- [x] Java: JDK 21 and Gradle toolchain in `core/`
- [x] First domain types: `Order`, `Side`, `OrderStore` with JUnit 5 tests
- [x] Install through the Nix configuration: Go, C++ (CMake, clang-tidy), OrbStack,
      k3d, kubectl, Helm, Tilt, Dagger (Rust stays on rustup)
- [x] `aether-trader` repo created with a C++ hello world, format and lint config
- [x] C++ in `aether-trader`: `make check trader` green
- [x] Go: `gateways/cmd/fix/main.go` logs one line with `slog`; `make check gateways`
      green
- [ ] Rust: `dataplane/src/main.rs` prints one line; `make check dataplane` green

## Phase 1 - Transport foundations (current)
- [x] `EchoPublisher`: the `offer()` loop
      (`core/src/main/java/exchange/transport/EchoPublisher.java`)
  - [x] Branch on the long returned by `publication.offer(buffer, 0, length)`
  - [x] Map every negative code to its name: `BACK_PRESSURED`, `NOT_CONNECTED`,
        `ADMIN_ACTION`, `CLOSED`, `MAX_POSITION_EXCEEDED`
  - [x] Retry without advancing the message index on `BACK_PRESSURED`,
        `NOT_CONNECTED`, `ADMIN_ACTION`, with `BackoffIdleStrategy` between attempts;
        terminal codes exit with a reason
- [ ] `EchoSubscriber`: the poll loop
      (`core/src/main/java/exchange/transport/EchoSubscriber.java`)
  - [ ] Decode with `getStringAscii(offset)` in the `FragmentHandler`
  - [ ] Duty cycle: `subscription.poll(handler, 10)` then `idle.idle(fragments)`
- [ ] Verify all 20 messages arrive, in order, across two processes
- [ ] Verify `NOT_CONNECTED` handling by starting the publisher before the subscriber
- [ ] Measure `BusySpinIdleStrategy` against `BackoffIdleStrategy` CPU usage
- [ ] Force `BACK_PRESSURED` (shrink the term buffer or raise the message rate) and
      verify the retry path

## Phase 2 - Platform foundation
Agents run each step as next step / why / how, then show the result.
- [x] Move the Java build into `core/`; the root keeps no build files
- [ ] `schemas/`: SBE schema skeleton; codegen for Java
- [ ] Dockerfile for the first service
- [ ] k3d cluster on OrbStack
- [ ] Helm chart for the first service
- [ ] Tilt edit-deploy loop
- [ ] Telemetry: OpenTelemetry collector, Prometheus, Tempo, Loki, Grafana; first
      dashboard
- [ ] Dagger pipeline per domain and a pre-push hook; GitHub Actions calls the same
      pipeline
- [ ] Dev CLI in Go (`tools/aether`): `up`, `down`, `test`, `bench compare`

## Phase 3 - Matching core
- [ ] ADR-0002: book data structures, fixed-point policy (longs, no doubles),
      self-trade prevention policy
- [ ] Core API: submit, cancel, replace; events: accepted, rejected, resting, fill,
      partial fill; SBE messages in and out
- [ ] Instruments: tick size, lot size, minimum quantity; many books per core
- [ ] Limit orders with price-time priority; matching walks levels and emits fills
- [ ] Market orders, including empty and thin books
- [ ] Cancel; reject unknown or filled ids
- [ ] Replace: a size reduction at the same price edits the order in place and keeps
      its queue position; a price change or size increase cancels and re-inserts at
      the back; a new size at or below the filled quantity cancels the rest; one
      atomic command
- [ ] Time-in-force: IOC, FOK, then post-only
- [ ] Self-trade prevention
- [ ] Invariants after every operation: no crossed book; level quantity equals the
      sum of its orders; FIFO per level; a replace never moves an order ahead of
      earlier arrivals
- [ ] Property-based tests under random flow; filled buys equal filled sells
- [ ] Determinism test: the same sequence twice gives byte-identical state
- [ ] JMH benchmarks and per-operation latency histograms in `docs/benchmarks.md`,
      with hardware, OS, JVM and flags
- [ ] Bench tooling (Rust, `testbed/`): compare against the baseline; fail on a
      99th-percentile regression above 10%
- [ ] Allocation audit: zero bytes per operation in steady state
- [ ] Retire `OrderStore`

## Phase 4 - Determinism and replay
- [ ] `docs/DETERMINISM_RULES.md`, with the reason for each rule
- [ ] Input log of SBE commands; record a session
- [ ] Replay harness: two fresh cores, byte-compare; state hash
- [ ] LOBSTER converter and log inspector (Rust, `testbed/`)

## Phase 5 - Single-node cluster
- [ ] Spike: aeron-samples `BasicAuctionClusteredService`
- [ ] `ClusteredService` wrapping the core; SBE ingress and egress
- [ ] Order management: funding commands; available and held balances; balance check
- [ ] Pre-trade risk: price bands (last trade price until Phase 10), maximum size and
      notional
- [ ] Mass cancel, account kill switch, market halt and resume
- [ ] Symbols as replicated state
- [ ] `clientOrderId` idempotency
- [ ] Snapshot and restore, checked by state hash
- [ ] Edge adapter: the only bridge to services outside the cluster
- [ ] Load generator (Rust): fixed schedule, timed from the intended send time;
      order-to-acknowledgement histogram
- [ ] Aeron counters exported to Prometheus
- [ ] End-to-end test on local Kubernetes

## Phase 6 - Three-node high availability
- [ ] StatefulSet with stable names, archive volumes, in-memory `/dev/shm`
- [ ] Chaos Mesh: leader kill, node restart, partition, delay, packet loss
- [ ] Correctness checker (Go): every acknowledged order survives; resends create no
      duplicates
- [ ] Drift sentinel: state hashes compared across nodes
- [ ] Behavior flags: new logic switches on at a log position
- [ ] Chaos suite in the pipeline (`aether chaos`)

## Housekeeping
- [ ] License (leaning Apache-2.0)
- [ ] Branch protection on `main`
