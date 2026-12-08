# 0001. Plain Java, tabular RL and a minimal runtime

- **Status:** Accepted
- **Date:** 2026-12-02

## Context

Aura is a long-term research project developed by one person who wants to understand every part of
what is built. Starting from frameworks, neural networks or distributed infrastructure would hide
the mechanisms under study and spend time on plumbing instead of research.

## Decision

- Write Aura in **plain Java with Maven**, the author's main language.
- Start learning with **tabular Q-learning** on small, fully observable environments (`Corridor`,
  `GridWorld`), where every number in the Q-table can be inspected.
- Keep agent, environment, reward policy, episode loop, training schedule and reporting in
  **separate classes behind small contracts** (`IAgent`, `IEnvironment`).
- Keep the **runtime minimal**: an explicit `STOPPED → IDLE → RUNNING` lifecycle, one task at a
  time, invalid transitions rejected. No Spring, REST, database or threads until a concrete
  problem requires them.

## Consequences

- The system is easy to read, test and reason about; results are reproducible with seeds.
- Tabular states do not generalize to new maps; this is addressed deliberately in version 0.3.
- Features such as a rich console or persistence are postponed to the versions that need them
  (0.8 and 0.6).
- The boundary between the Java runtime and a neural training stack is left open until 0.6.
