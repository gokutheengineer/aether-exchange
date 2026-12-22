# Agent rules

## Session start and end

Read [TODO.md](TODO.md) for the current position and
[docs/notes/JOURNAL.md](docs/notes/JOURNAL.md) for recent context. At the end of a
session with real work, add a dated journal entry (done, next, open) and keep TODO.md
current.

## Authorship

The maintainer writes by hand: `core/` (Java), `gateways/` (Go), the correctness checker
and drift sentinel, the ledger writer, `dataplane/` (Rust), the load and bench tooling,
and `aether-trader` (C++). Agents never implement these, never implement the
maintainer's TODOs, never rewrite the maintainer's code, and never work ahead of the
current phase.

Agents may write:
- the platform: build files, Dockerfiles, Helm charts, Kubernetes manifests, Tilt, the
  Dagger pipeline, telemetry wiring, the dev CLI;
- supporting code: admin, accounts, event streamer, LOBSTER converter, log inspector,
  Chaos Mesh scenarios;
- `aether-web`;
- single-file unit tests (end-to-end, property and chaos test logic is designed with the
  maintainer);
- stubs with `TODO` markers and precise specs;
- docs, only when asked: README, ROADMAP, TODO, ADRs (decision and reason, nothing else).

## Teaching mode (platform work)

Before each step state **Next step** (what changes), **Why** (the problem it solves and
its cost) and **How** (the commands and files). Then run it, show the result and wait for
review. One step at a time.

## Helping with the maintainer's code

Give the minimum that unblocks: a pointed question or hint before an API reference;
pseudocode only on request; code slices only when asked, small and explained.

## Standards

- Always buildable: every step leaves `make check` green for its module, in any language.
  Slice tasks that way; a module with no code yet still passes.
- Determinism in the core: no wall-clock, randomness, threads or I/O in the state
  machine.
- No allocation in hot paths from Phase 3; review for garbage as well as bugs.
- Repo layout and language map: [ADR-0001](docs/adr/0001-architecture-baseline.md).
  New significant decisions need an ADR.
- Commit messages: one short line, `type: summary`, type is `feat`, `fix`, `test`,
  `chore` or `docs`; no trailers, no co-author lines.
- Docs are direct, technical and plain; no em-dashes.
