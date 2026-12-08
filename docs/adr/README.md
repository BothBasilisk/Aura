# Architecture decision records

An architecture decision record (ADR) captures one significant decision: the context that forced
it, the decision itself and its consequences. ADRs are never rewritten after acceptance; a later
decision that changes course gets a new ADR that *supersedes* the old one.

| # | Decision | Status |
|---:|---|---|
| [0001](0001-plain-java-minimal-runtime.md) | Plain Java, tabular RL and a minimal runtime | Accepted |
| [0002](0002-generic-typed-tasks.md) | Generic typed tasks executed by the runtime | Accepted |
| [0003](0003-curiosity-first-roadmap.md) | A curiosity-first roadmap with observable milestones | Accepted |
| [0004](0004-packages-by-feature.md) | Packages organized by feature | Accepted |

## Writing a new ADR

Copy the structure below into `NNNN-short-title.md`, using the next free number, and add it to the
table above in the same pull request as the change it describes.

```markdown
# NNNN. Title

- **Status:** Proposed | Accepted | Superseded by NNNN
- **Date:** YYYY-MM-DD

## Context
## Decision
## Consequences
```
