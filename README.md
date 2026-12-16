# Aether Exchange

[![CI](https://github.com/gokutheengineer/aether-exchange/actions/workflows/ci.yml/badge.svg)](https://github.com/gokutheengineer/aether-exchange/actions/workflows/ci.yml)

A production-grade electronic exchange, built from first principles on
[Aeron](https://github.com/aeron-io/aeron): a deterministic, RAFT-replicated in-memory
matching core, separated from the durable ledger, fronted by stateless gateways.

**Status: early development.** The matching core and cluster foundations are being built
first; see [ROADMAP.md](ROADMAP.md) for the full plan and [TODO.md](TODO.md) for the
detailed task breakdown and current position.

## Architecture at a glance

```
 FIX clients ──> FIX gateway (Artio)  [Java] ──┐
                                               ├──> Aeron Cluster (RAFT, 3 nodes)  [Java]
 browsers ─────> web gateway (WebSocket) [Go] ─┘    ├── OMS (risk, idempotency)
                                                    └── matching engine (price-time)
                                                         │ egress: fills, market data
                                                         ├──> market data          [Rust]
                                                         │    multicast feed ──> feed handler [C++]
                                                         │    WebSocket feed ──> browsers
                                                         v
                                                    ledger buffer ──> Postgres     [Go]
                                                                      (books of record)
```

**Languages follow task shape** ([ADR-0001](docs/adr/0001-language-per-tier.md),
[ADR-0002](docs/adr/0002-fix-order-entry-sbe-multicast.md)): Java 21 for the replicated
deterministic core and the FIX gateway (Aeron Cluster and Artio are Java-native), Go for
stateless network services, Rust where GC pauses would become tail latency, C++ for the
market data feed handler, TypeScript for the UI. Tiers communicate only through schemas
(SBE inside, FIX at the order-entry edge) - never shared code.

Design principles:

- **Determinism is sacred.** The replicated core is a pure state machine: no wall-clock,
  no randomness, no I/O, no threads inside the FSM. Same input log, same state, on every
  node and on every replay.
- **The hot path owns no durability.** Balances and fills reach the database
  asynchronously through a replicated ledger buffer; the matching path never waits on a
  disk or a network round-trip to a DB.
- **Mechanical sympathy.** Single-writer principle, allocation-free steady state,
  bounded queues, explicit back-pressure.

## Engineering approach

Every line of production code is written and reviewed by the maintainer. AI tooling
assists with build scaffolding, test harnesses, and code review; it does not author
implementations. Significant design decisions are recorded as ADRs in
[`docs/adr/`](docs/adr/). Progress is tracked against hard per-phase acceptance gates
in [ROADMAP.md](ROADMAP.md).

## Building

```
./gradlew build     # compile + tests (JDK 21 via Gradle toolchain)
./gradlew test
```

## License

TBD before first publish (leaning Apache-2.0).
