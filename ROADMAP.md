# Roadmap

The destination: an exchange a small trading venue could actually run - matching engine,
highly-available replicated core, gateways, market data, ledger, accounts, admin, UI.
Built one runnable, tested phase at a time. Each phase has a hard "done when" gate;
nothing advances on vibes.

**Languages** (see [ADR-0001](docs/adr/0001-language-per-tier.md), amended by
[ADR-0002](docs/adr/0002-fix-order-entry-sbe-multicast.md)): the replicated core, the
cluster edge and the FIX order-entry gateway are **Java** (Aeron Cluster is Java-only;
the FIX engine, Artio, is built on Aeron). Outside that boundary, language follows task
shape: **Go** for stateless network services (web gateway, ledger writer, accounts,
admin), **Rust** where GC pauses become tail latency (market data distributor, load
generator), **C++** for the feed handler (the client that rebuilds the book from the
multicast feed, the way trading firms build theirs), **TypeScript** for the UI. Tiers
meet only at schemas (SBE inside the system, FIX at the order-entry edge), never at code.

Cross-cutting rules from day one:

- Every phase lands with tests that define "done" (end-to-end where possible).
- CI (GitHub Actions) stays green on `main`.
- Significant design choices get an ADR in `docs/adr/`.
- No allocation, no blocking, no wall-clock in hot paths once Phase 2 begins.
- SBE is the encoding of every internal wire message, from the first one
  ([ADR-0002](docs/adr/0002-fix-order-entry-sbe-multicast.md)).
- Latency is measured, never claimed: from Phase 2 every hot path records a latency
  histogram (HdrHistogram: median, 99th, 99.9th percentile, max). Load drivers time each
  request from when it was due to be sent, so a stall cannot hide the requests queued
  behind it (coordinated omission).
- Published numbers come from the benchmark machine: Linux, isolated cores, pinned
  threads, busy-spin idle strategy. `docs/benchmarks.md` records hardware, kernel, JVM
  version and flags next to every number.

## Phase 1 - Transport foundations  `[in progress]`
Aeron pub/sub fundamentals: log buffers, `offer()` return codes, back-pressure as a
first-class signal, idle strategies.
**Done when:** echo publisher/subscriber exchange messages across processes and
back-pressure / not-connected cases are handled correctly, not ignored.

## Phase 2 - Matching core (pure Java, no I/O)
A standalone, deterministic limit order book and matcher: price-time priority; limit and
market orders first, then IOC/FOK and post-only; cancel/replace; self-trade prevention.
Instruments carry tick size, lot size and minimum quantity, validated on entry; one core
holds many books. Property-based tests (book invariants hold under random order flow),
JMH benchmarks, per-operation latency histograms, allocation-free steady state.
**Done when:** invariant tests pass under randomized flow, throughput and latency
histograms are recorded on the benchmark machine, and a profiler shows zero garbage per
order in steady state.

## Phase 3 - Determinism and replay
Write `docs/DETERMINISM_RULES.md`. Define the first SBE schema (core commands) and record
sessions as an input log of SBE messages. Build a replay harness: feed a recorded input
log to the core twice, byte-compare final state. Convert real order flow (LOBSTER's free
Nasdaq order-by-order sample days) into the input log, so replay and benchmarks run on
real market behavior, not only synthetic flow.
**Done when:** replay of any recorded session, including a converted real trading day,
reproduces identical state, twice.

## Phase 4 - Single-node cluster (OMS + matching in the FSM)
Wrap the core in an Aeron Cluster `ClusteredService`: SBE order/cancel commands via
ingress, fills and execution events on egress, `clientOrderId` idempotency, snapshot and
restore. OMS: funding (deposit and withdrawal commands; available and held balances,
held when an order is accepted, released on cancel, settled on fill), pre-trade risk
(balance check, price bands around a reference price, maximum order size and notional),
mass cancel, account kill switch, market halt and resume. Symbols are replicated state,
added and configured by command. A load driver measures order-to-acknowledgement latency
end to end.
**Done when:** a single-node cluster accepts orders, matches deterministically, restarts
from snapshot + log with identical state; every risk control has an end-to-end test; the
order-to-acknowledgement latency histogram is recorded on the benchmark machine.

## Phase 5 - High availability: 3-node cluster
Multi-node bootstrap, leader election, failover, catch-up. Chaos scripts: kill the
leader mid-flow, restart a dead node, partition the network, slow a follower, drop
packets (Linux traffic control); verify convergence and idempotency.
**Done when:** every chaos scenario is scripted and repeatable; book state converges
byte-identically on all nodes; every acknowledged order survives a leader kill, and
client resends after failover create no duplicates. *(First deployable HA milestone.)*

## Phase 6 - Order entry: FIX and web gateways  `[Go enters]`
FIX order entry on **Artio**, in the Java edge that owns the Aeron ingress/egress
boundary ([ADR-0002](docs/adr/0002-fix-order-entry-sbe-multicast.md)): logon,
heartbeats, sequence numbers, resend and gap fill; new order, cancel, cancel/replace,
execution reports; cancel-on-disconnect; per-session order rate limits. A stateless
**Go** WebSocket gateway serves the browser. SBE codegen extends to Go. Gateways hold
zero trading state.
**Done when:** a QuickFIX/J client (an independent FIX engine) logs on, submits, cancels,
replaces and receives fills; after a forced disconnect it logs back on and recovers missed
messages by sequence number, and cancel-on-disconnect cancels its resting orders when
requested; a gateway can be killed and restarted mid-session with no order lost or
duplicated.

## Phase 7 - Market data  `[Rust and C++ enter]`
A **Rust** distributor turns cluster egress into two feeds. The primary feed is
order-by-order SBE over UDP multicast: sequence-numbered, sent on redundant A and B lines,
with a snapshot channel and a retransmission service for recovery (the model of CME
MDP 3.0 and Nasdaq ITCH). The secondary feed serves price-level depth and trades over
WebSocket to the browser, with conflation for slow consumers. Rust because thousands of
subscriber connections turn GC pauses directly into tail latency. A **C++** feed handler
consumes the multicast feed: merges the A and B lines, detects gaps, recovers, and
maintains the book.
**Done when:** the C++ feed handler builds and maintains a correct local book from the
multicast feed alone, including after an injected gap and with one line down; the browser
feed stays correct for slow consumers.

## Phase 8 - Ledger and settlement  `[Go]`
Journal events from the core into a replicated ledger buffer; asynchronous batch writer
to Postgres **in Go**; balance/settlement model; reconciliation job proving journal vs
DB match.
**Done when:** every fill is queryable in Postgres and reconciliation reports zero drift
under sustained load and writer restarts.

## Phase 9 - Accounts, auth, fees  `[Go + Java]`
Account lifecycle and API keys/signing as a **Go** service, driving the deposit and
withdrawal commands that exist since Phase 4; maker/taker fee schedules applied in the
deterministic **Java** core (fees touch balances, balances are replicated state), fee
accrual into the ledger.
**Done when:** two accounts trade with correct fees and their DB balances reconcile to
the ledger exactly.

## Phase 10 - Admin and operations  `[Go]`
Admin API + console over the core's controls: symbol management, halt/resume markets,
kill switch, session kill. Operability: metrics, structured logs, health checks,
docker-compose deployment of the full stack.
**Done when:** the whole exchange starts with one command, is observable on a dashboard,
and a market can be halted and resumed live.

## Phase 11 - Trading UI  `[TypeScript]`
Web trading front-end: live book, order entry, open orders, fills - driven entirely by
the public gateway and market data APIs.
**Done when:** a stranger can clone the repo, run one command, open a browser, and trade.

## Phase 12 - Hardening and release  `[Rust load harness]`
Sustained load tests driven by a **Rust** load generator that scales up the Phase 4 load
driver (it must outrun the exchange to stress it), chaos suite in CI, security review of
the FIX and web gateway surface, versioned release with migration/upgrade notes, full
documentation pass.
**Done when:** a tagged 1.0 exists that survives the load and chaos suites, with docs a
newcomer can deploy from.
