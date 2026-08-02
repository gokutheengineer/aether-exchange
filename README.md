# Aether Exchange

A production-grade electronic exchange, built from first principles on
[Aeron](https://github.com/aeron-io/aeron): a deterministic, RAFT-replicated in-memory
matching core, separated from the durable ledger, fronted by stateless gateways.

**Status: early development.** The matching core and cluster foundations are being built
first; see [ROADMAP.md](ROADMAP.md) for the full plan and [TODO.md](TODO.md) for the
detailed task breakdown and current position.

## Architecture at a glance

```
 clients ──> stateless gateways ──> Aeron Cluster (RAFT, 3 nodes)      [Java]
             (gRPC / WebSocket)      ├── OMS (risk, idempotency)
                  [Go]               └── matching engine (price-time priority)
                                          │ egress: fills, market data
                                          ├──> market data fan-out      [Rust]
                                          v
                                     ledger buffer ──> Postgres         [Go]
                                                       (books of record)
```

**Languages follow task shape** ([ADR-0001](docs/adr/0001-language-per-tier.md)):
Java 21 for the replicated deterministic core (Aeron Cluster is Java-native), Go for
stateless network services, Rust where GC pauses would become tail latency, TypeScript
for the UI. Tiers communicate only through schemas (SBE, protobuf) - never shared code.

Design principles:

- **Determinism is sacred.** The replicated core is a pure state machine: no wall-clock,
  no randomness, no I/O, no threads inside the FSM. Same input log, same state, on every
  node and on every replay.
- **The hot path owns no durability.** Balances and fills reach the database
  asynchronously through a replicated ledger buffer; the matching path never waits on a
  disk or a network round-trip to a DB.
- **Mechanical sympathy.** Single-writer principle, allocation-free steady state,
  bounded queues, explicit back-pressure.

## Authorship

All production code in this repository is written by hand by its author. AI tooling is
used the way a good colleague would be: for design review, code review, scaffolding of
build files and failing tests, and explanations - never to write the implementation.

## Building

```
./gradlew build     # compile + tests (JDK 21 via Gradle toolchain)
./gradlew test
```

## License

TBD before first publish (leaning Apache-2.0).
