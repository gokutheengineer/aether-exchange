# Roadmap

The destination: an exchange a small trading venue could actually run - matching engine,
highly-available replicated core, gateways, market data, ledger, accounts, admin, UI.
Built one runnable, tested phase at a time. Each phase has a hard "done when" gate;
nothing advances on vibes.

**Languages** (see [ADR-0001](docs/adr/0001-language-per-tier.md)): the replicated core
and cluster edge are **Java** (Aeron Cluster is Java-only). Outside that boundary,
language follows task shape: **Go** for stateless network services (gateways, ledger
writer, accounts, admin), **Rust** where GC pauses become tail latency (market data
distributor, load generator), **TypeScript** for the UI. Tiers meet only at schemas
(SBE / protobuf), never at code.

Cross-cutting rules from day one:

- Every phase lands with tests that define "done" (end-to-end where possible).
- CI (GitHub Actions) stays green on `main`.
- Significant design choices get an ADR in `docs/adr/`.
- No allocation, no blocking, no wall-clock in hot paths once Phase 2 begins.

## Phase 1 - Transport foundations  `[in progress]`
Aeron pub/sub fundamentals: log buffers, `offer()` return codes, back-pressure as a
first-class signal, idle strategies.
**Done when:** echo publisher/subscriber exchange messages across processes and
back-pressure / not-connected cases are handled correctly, not ignored.

## Phase 2 - Matching core (pure Java, no I/O)
A standalone, deterministic limit order book and matcher: price-time priority; limit and
market orders first, then IOC/FOK and post-only; cancel/replace. Property-based tests
(book invariants hold under random order flow), JMH benchmarks, allocation-free steady
state.
**Done when:** invariant tests pass under randomized flow, benchmarks exist with
recorded numbers, and a profiler shows zero garbage per order in steady state.

## Phase 3 - Determinism and replay
Write `docs/DETERMINISM_RULES.md`. Build a replay harness: feed a recorded input log to
the core twice, byte-compare final state.
**Done when:** replay of any recorded session reproduces identical state, twice.

## Phase 4 - Single-node cluster (OMS + matching in the FSM)
Wrap the core in an Aeron Cluster `ClusteredService`: order/cancel commands via ingress,
risk and balance checks (OMS), `clientOrderId` idempotency, fills on egress, snapshot
and restore.
**Done when:** a single-node cluster accepts orders, matches deterministically, restarts
from snapshot + log with identical state.

## Phase 5 - High availability: 3-node cluster
Multi-node bootstrap, leader election, failover, catch-up. Chaos scripts: kill the
leader mid-flow, restart a dead node, verify convergence and idempotency.
**Done when:** kill-leader and restart-catch-up are scripted, repeatable, and the book
state converges byte-identically on all nodes. *(First genuinely showcase-worthy
milestone.)*

## Phase 6 - Protocol and gateway tier  `[Go enters]`
A real wire protocol (SBE) and stateless gateways **in Go**: gRPC and WebSocket order
entry, session auth, validation - behind a thin Java edge adapter that owns the Aeron
ingress/egress boundary. Gateways hold zero trading state. SBE codegen wired for Java
and Go from one schema.
**Done when:** an external client submits, cancels, and receives fills without touching
the cluster API; a gateway can be killed and replaced mid-session.

## Phase 7 - Market data  `[Rust enters]`
L2 depth feed and trade feed from cluster egress, distributed by a **Rust** fan-out
service: snapshots + incremental updates, conflation for slow consumers,
sequence-numbered recovery. Rust because thousands of subscriber connections turn GC
pauses directly into tail latency.
**Done when:** a client can build and maintain a correct local book from the feed alone,
including after a gap.

## Phase 8 - Ledger and settlement  `[Go]`
Journal events from the core into a replicated ledger buffer; asynchronous batch writer
to Postgres **in Go**; balance/settlement model; reconciliation job proving journal vs
DB match.
**Done when:** every fill is queryable in Postgres and reconciliation reports zero drift
under sustained load and writer restarts.

## Phase 9 - Accounts, auth, fees  `[Go + Java]`
Account lifecycle and API keys/signing as a **Go** service; maker/taker fee schedules
applied in the deterministic **Java** core (fees touch balances, balances are
replicated state), fee accrual into the ledger.
**Done when:** two accounts trade with correct fees and their DB balances reconcile to
the ledger exactly.

## Phase 10 - Admin and operations  `[Go]`
Admin API + console: symbol management, halt/resume markets, session kill. Operability:
metrics, structured logs, health checks, docker-compose deployment of the full stack.
**Done when:** the whole exchange starts with one command, is observable on a dashboard,
and a market can be halted and resumed live.

## Phase 11 - Trading UI  `[TypeScript]`
Web trading front-end: live book, order entry, open orders, fills - driven entirely by
the public gateway and market data APIs.
**Done when:** a stranger can clone the repo, run one command, open a browser, and trade.

## Phase 12 - Hardening and release  `[Rust load harness]`
Sustained load tests driven by a **Rust** load generator + latency harness (it must
outrun the exchange to stress it), chaos suite in CI, security review of the gateway
surface, versioned release with migration/upgrade notes, full documentation pass.
**Done when:** a tagged 1.0 exists that survives the load and chaos suites, with docs a
newcomer can deploy from.
