# ADR-0002: FIX order entry on Artio, SBE from the first wire message, multicast market data

- **Status:** accepted
- **Date:** 2026-12-16

## Context
ADR-0001 put order entry in Go behind gRPC and WebSocket, planned a hand-rolled binary
encoding for Phase 4 to be replaced by SBE in Phase 6, and described market data as a
fan-out service. Professional venues take orders over FIX and publish binary
order-by-order feeds over UDP multicast. Generic web APIs skip the problems that make
exchange connectivity hard: session sequence numbers, resend and gap fill,
cancel-on-disconnect, feed gaps and line arbitration. The interim Phase 4 encoding would
be thrown away two phases later.

## Decision
- **Order entry speaks FIX through Artio**, the FIX engine from the Aeron authors, built
  on Aeron. The FIX gateway runs in Java at the cluster edge, so no Go hop sits on the
  order path. QuickFIX/J is the independent counterparty in tests.
- **Go keeps one gateway:** WebSocket for the browser UI. gRPC and protobuf are dropped.
- **SBE encodes every internal wire message from the first one:** the Phase 3 input log
  and Phase 4 ingress/egress. One schema; sbe-tool generates Java now, Go and Rust
  codecs when those languages enter.
- **The primary market data feed is order-by-order SBE over UDP multicast**,
  sequence-numbered, on redundant A and B lines, with a snapshot channel and a
  retransmission service (the model of CME MDP 3.0 and Nasdaq ITCH). The Rust
  distributor publishes it and also serves price-level depth over WebSocket to the
  browser.
- **C++ enters for the feed handler**, the client that merges the A and B lines,
  recovers from gaps and maintains the book.

## Alternatives considered
- **QuickFIX/J as the gateway engine:** the most widely deployed open-source Java FIX
  engine, but not designed for garbage-free operation and not built on Aeron. Kept as
  the test counterparty, which also proves interoperability between two engines.
- **QuickFIX/Go in a Go gateway:** keeps ADR-0001's Go gateway, but adds a Go-to-Java hop
  on every order and keeps FIX session state away from the Aeron edge.
- **Hand-rolled binary until Phase 6:** less to learn up front, guaranteed rewrite.
- **WebSocket-only market data:** enough for a browser, not the shape of a venue feed.

## Consequences
- Easier: one hop fewer on the order path; session recovery, cancel-on-disconnect and
  feed recovery become explicit, testable requirements.
- Harder: Artio's engine/library model to learn; SBE codegen in the build from Phase 3;
  multicast and network chaos need Linux (or containers) for realistic tests; a fourth
  toolchain (CMake) in CI from Phase 7.
- Committed: ADR-0001's order-entry row is replaced by this ADR; its other rows stand.
