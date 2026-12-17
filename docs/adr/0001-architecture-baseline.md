# ADR-0001: Architecture baseline

- **Status:** accepted
- **Date:** 2026-12-17

## Decisions

| Decision | Reason |
|---|---|
| Replicated core on Aeron Cluster | Consensus, archive and snapshots are built and proven; we write the state machine |
| Three repos: `aether-exchange` (monorepo in domains), `aether-trader` (C++), `aether-web` (TypeScript) | Split by consumer, not language: the trader and the web interface may use only the public protocols |
| Each language's toolchain lives inside its domain; the root holds no build files | Four toolchains stay independent |
| Java only in `core/`: matching, order management and risk, clustered service, edge adapter | Aeron Cluster's service API is Java; everything outside it can be Go or Rust |
| Order entry speaks FIX, through a Go gateway on QuickFIX/Go behind the edge adapter | FIX is the industry's order-entry protocol; the extra hop is local Aeron IPC, a few microseconds |
| SBE for every internal wire message, from the first one | No throwaway encoding; one schema generates Java, Go, Rust and C++ codecs |
| Order management and matching in one cluster, as two modules that talk only through SBE messages | One consensus round per order and atomic holds; either module can still move to its own cluster |
| Primary market data: order-by-order SBE over UDP multicast, sequence-numbered, on A and B lines, with a snapshot channel and retransmission | The shape of real venue feeds (CME MDP 3.0, Nasdaq ITCH) |
| C++ feed handler and market maker in `aether-trader` | The client side trading firms build, mostly in C++ |
| No separate ledger cluster: the archive is the buffer; the writer commits each batch with its log position | Restarts neither lose nor duplicate rows, with one cluster fewer |
| OpenTelemetry outside the core; inside, Aeron counters read by an exporter outside the state machine | No I/O in the state machine |
| Dagger pipeline, run by a pre-push hook and by any CI; k3d for Kubernetes; Chaos Mesh for faults | The pipeline does not depend on hosted CI |
| Benchmarks on the laptop for regressions; published numbers from a rented bare-metal Linux run | macOS cannot isolate or pin cores |
