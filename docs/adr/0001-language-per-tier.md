# ADR-0001: Language per tier - Java core, Go services, Rust on the data plane

- **Status:** accepted; order-entry row and market data feed amended by
  [ADR-0002](0002-fix-order-entry-sbe-multicast.md)
- **Date:** 2026-08-02

## Context

The replicated core must run inside Aeron Cluster, whose `ConsensusModule` and
`ClusteredService` APIs are Java-only. Everything outside the cluster boundary talks
over wire protocols (SBE, gRPC, WebSocket), so language choice there is free and
should follow task shape, not habit. The project deliberately uses more than one
language in the periphery: partly because each tier has a genuinely better-suited
tool, partly because the polyglot boundary work (one SBE schema, many codecs) is
itself a core exchange-engineering skill.

## Decision

Language is chosen per tier by task shape:

| Tier | Language | Why this shape fits |
|---|---|---|
| Cluster core: OMS + matching FSM, snapshots (Phases 1-5) | **Java 21** | Aeron Cluster is Java-only; determinism + allocation-free steady state are achievable and well-trodden on the JVM |
| Ingress/egress edge adapter | **Java** | Sits on the Aeron client API; keeps the cluster boundary in the ecosystem that owns it |
| Order-entry gateways: gRPC + WebSocket, session auth (Phase 6) | **Go** | Best-in-class gRPC/HTTP/WebSocket ecosystem; stateless request/response services are Go's home turf |
| Market data distributor: fan-out, conflation, gap recovery (Phase 7) | **Rust** | Thousands of subscriber connections where GC pauses directly become tail latency; no-GC predictability is the requirement |
| Ledger/DB writer + reconciliation (Phase 8) | **Go** | Batch consumer writing Postgres; straightforward concurrent I/O service |
| Accounts/API-key service (Phase 9) | **Go** | CRUD + crypto verification service. NOTE: fee *calculation* stays in the Java core - fees affect balances, balances are deterministic state |
| Admin API + console backend (Phase 10) | **Go** | Internal HTTP service |
| Load generator + latency harness (Phase 12) | **Rust** | Must outrun the exchange to stress it; precise timing without GC jitter |
| Trading UI (Phase 11) | **TypeScript** | It's a browser |

The cross-language contract is the **SBE schema** (sbe-tool generates Java, Go, and
Rust codecs from one schema file) plus gRPC/protobuf at the public edge. No service
ever links against another service's code; they meet only at schemas.

## Alternatives considered

- **All Java.** Simplest toolchain, but wastes the natural protocol seams, and Go/Rust
  are objectively stronger for the gateway and fan-out shapes respectively.
- **Rust everywhere outside the core.** Predictable latency everywhere, but Rust buys
  nothing over Go for CRUD/batch services and costs development speed there.
- **Go everywhere outside the core.** One extra toolchain instead of two, but the
  market data distributor and load generator are exactly where GC pauses hurt.
- **Non-Aeron core in Rust.** Would require writing or adopting a RAFT + replay stack
  to replace Aeron Cluster; a different and far larger project.

## Consequences

- Easier: each tier uses the ecosystem built for its job; the repo demonstrates
  cross-language schema discipline (a real exchange skill).
- Harder: three toolchains in CI (Gradle, Go, Cargo); SBE codegen wired into all
  three builds; contributors need at least reading fluency in all three languages.
- Committed: languages enter only when their phase begins (Go at Phase 6, Rust at
  Phase 7); no speculative scaffolding before that.
