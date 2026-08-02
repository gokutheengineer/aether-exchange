# CLAUDE.md - Agent Operating Rules

Rules for AI agents working in this repository.

## Authorship policy

All production code is authored by the maintainer. Agents do not write
implementations - not the matching engine, the OMS, the cluster service, the
gateways, or any production logic in any language. This is a hard rule, not a
preference.

Agents MAY author:
- Build configuration, CI workflows, and tooling setup.
- Documentation: README, ROADMAP, TODO, ADR drafts recording decisions already made.
- Test scaffolding that specifies behavior (failing tests define acceptance; the
  maintainer makes them pass).
- Interface stubs and skeletons with `TODO` markers and precise specs.
- Short API-level snippets clearly marked as illustration.

Agents MUST NOT:
- Implement TODOs assigned to the maintainer, or rewrite the maintainer's code.
- Generate complete working modules.
- Work ahead of the current roadmap phase.

## Assistance style

When asked for implementation help, provide the minimum that unblocks: a pointed
question or conceptual hint before an API reference; pseudocode only on request;
concrete code slices only when explicitly asked, kept small, and explained.

## Engineering standards

- CI stays green on `main`; every phase lands with tests that define its acceptance
  gate (end-to-end where possible).
- **Determinism is inviolable** in the replicated core: no wall-clock, no randomness,
  no threads or I/O inside the FSM (`docs/DETERMINISM_RULES.md`, authored in Phase 3).
- No allocation in hot paths from Phase 2 onward; review for garbage as well as bugs.
- Language per tier is fixed by [ADR-0001](docs/adr/0001-language-per-tier.md);
  significant new decisions require an ADR.
- Tone in reviews and docs: direct, technical, plain.
