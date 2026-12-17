# Roadmap

An exchange a small venue could run, plus a trading client that uses it like a market
participant. One tested phase at a time; a phase ends at its "done when" gate.
Repositories, domains and languages: [ADR-0001](docs/adr/0001-architecture-baseline.md).

## Rules

- Tests define "done", end-to-end where possible.
- The pipeline stays green on `main`.
- Every service ships with a container, a Helm chart and telemetry.
- No allocation, blocking or wall-clock in hot paths from Phase 3.
- SBE on every internal wire.
- Latency is reported as percentiles at a stated throughput, timed from when each
  request was due (coordinated omission), with the hardware it ran on.
- Significant decisions get an ADR.

## Phases

| # | Phase | Languages | Done when |
|---|---|---|---|
| 0 | Toolchains | all | every language builds and tests a hello world with formatter and linter |
| 1 | Transport foundations | Java | echo works across processes; back-pressure and not-connected are handled |
| 2 | Platform foundation (agents build and explain each step) | Go | `aether up` starts the stack on local Kubernetes with a live dashboard; the pipeline passes locally and in CI |
| 3 | Matching core | Java, Rust | invariants hold under random flow; zero allocation; goal of 1M operations a second at 99th percentile ≤ 4 µs; the pipeline fails on a 10% regression |
| 4 | Determinism and replay | Java, Rust | a real Nasdaq day (LOBSTER) replays to identical state, twice |
| 5 | Single-node cluster | Java, Rust | identical state after snapshot restore; every risk control tested end to end; order-to-acknowledgement latency recorded |
| 6 | Three-node high availability | Java, Go | every chaos scenario passes; no acknowledged order lost or duplicated; a rolling upgrade behind a behavior flag keeps nodes identical |
| 7 | Order entry: FIX and web gateways | Go | a QuickFIX/J client trades and recovers by sequence number; a gateway restart loses nothing |
| 8 | Market data and feed handler | Rust, C++ | the feed handler keeps a correct book through a gap and with one line down |
| 9 | Market-making client | C++ | tick-to-trade latency recorded |
| 10 | Index price | Rust | price bands follow the index; replay stays identical |
| 11 | Read replicas | Rust | reads never touch the leader; replica state matches the core |
| 12 | Ledger | Go | zero drift under load and writer restarts; ledger lag pauses withdrawals, never trading |
| 13 | Funding, accounts, fees | Go, Java | balances reconcile exactly; a crash mid-transfer never credits twice |
| 14 | Admin and operations | Go | live halt and resume; alerts on drift, lag and errors; `main` deploys automatically |
| 15 | Web interface (agents) | TypeScript | a newcomer trades from a browser after one command |
| 16 | Hardening and 1.0 | all | load and chaos suites pass; numbers published from a Linux run; 1.0 tagged |
| opt | Split matching into its own cluster | Java | the cost of the second consensus round is measured |

## Milestones

| After phase | Milestone |
|---|---|
| 2 | Platform ready: `aether up` and the pipeline work |
| 3 | First numbers: tested matching core with latency results |
| 5 | First working exchange: single node, risk checks, snapshot recovery |
| 6 | Fault-tolerant core: three nodes survive losing one |
| 9 | First trade from outside: the C++ market maker trades over FIX |
| 13 | Money end to end: deposit, trade with fees, withdraw, reconciled |
| 16 | 1.0 release |

Task breakdowns for the next phases: [TODO.md](TODO.md).
