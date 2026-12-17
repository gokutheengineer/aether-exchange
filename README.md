# Aether Exchange

[![CI](https://github.com/gokutheengineer/aether-exchange/actions/workflows/ci.yml/badge.svg)](https://github.com/gokutheengineer/aether-exchange/actions/workflows/ci.yml)

A production-grade electronic exchange on [Aeron](https://github.com/aeron-io/aeron): a
deterministic, RAFT-replicated matching core, stateless gateways, an order-by-order market
data feed, and a ledger kept off the hot path.

![Overall](https://img.shields.io/badge/overall-1%25-3fb950?style=for-the-badge)
![Next milestone](https://img.shields.io/badge/next%3A%20platform%20ready-11%25-1f6feb?style=for-the-badge)

**Status:** early development. Phases and gates: [ROADMAP.md](ROADMAP.md). Next tasks:
[TODO.md](TODO.md). Decisions: [docs/adr/](docs/adr/). The maintainer writes the core by
hand; agents build the platform and supporting code under the rules in
[CLAUDE.md](CLAUDE.md).

## Architecture

```
 FIX clients ───> FIX gateway      [Go] ─┐
 browsers ──────> web gateway      [Go] ─┼─> edge adapter [Java] ─> Aeron Cluster, 3 nodes [Java]
 deposits ──────> funding gateway  [Go] ─┤                           ├── order management, risk
 venue prices ──> index price    [Rust] ─┘                           └── matching
                                                                          │ events
                        ┌─────────────────────────────────────────────────┤
                        v                                                 v
 dataplane [Rust]: market data, read replicas            ledger writer [Go] ─> Postgres
                        │ order-by-order feed, A and B lines
                        v
 aether-trader [C++]: feed handler, market maker ─> FIX gateway
```

## Layout

```
schemas/     SBE messages, FIX spec
core/        Java: matching, order management, clustered service, edge adapter
gateways/    Go: FIX, web, funding
dataplane/   Rust: market data, read replicas, index price
ledger/      Go: ledger writer, reconciliation, event streamer
ops/         Go: admin, accounts, drift sentinel
testbed/     Rust and Go: load, latency, replay, chaos
tools/       Go: dev CLI, pipeline
deploy/      Helm charts, cluster and telemetry config
docs/        ADRs, journal
```

Each domain owns its toolchain; the root holds no build files. A domain appears when its
phase starts. The C++ trading client (`aether-trader`) and the web interface
(`aether-web`) live in their own repositories and use only the public protocols.

## Principles

- **Determinism:** the core is a pure state machine; the same log gives the same state
  on every node and every replay.
- **No durability on the hot path:** the ledger writer reads the cluster's events and
  commits each batch with its log position.
- **Mechanical sympathy:** single writer, allocation-free steady state, bounded queues,
  explicit back-pressure.
- **Measured, not claimed:** latency as percentiles at a stated throughput, with the
  hardware it ran on.

## Build

```
cd core && ./gradlew build
```

## License

TBD (leaning Apache-2.0).
