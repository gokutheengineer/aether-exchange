# Aether Exchange

An exchange built on [Aeron](https://github.com/aeron-io/aeron). The matching core runs
as a Raft-replicated state machine on Aeron Cluster; gateways, market data and the ledger
sit around it.

![Project progress](docs/assets/progress.svg)

Early development. Phases: [ROADMAP.md](ROADMAP.md). Current tasks: [TODO.md](TODO.md).
Decisions: [docs/adr/](docs/adr/).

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

A directory appears when its phase starts. `aether-trader` and `aether-web` are separate
repositories.

## Build

```
make                                  # list commands
make test                             # every module
make test core                        # one module
make test core OrderStoreTest         # one part
```
