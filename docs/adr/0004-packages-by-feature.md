# 0004. Packages organized by feature

- **Status:** Accepted
- **Date:** 2026-12-08

## Context

The packages had grown with three different conventions at once: `IAgent` and `IEnvironment` lived
in `interfaces` sub-packages, while `IRewardPolicy`, `ITask` and `IMapLoader` lived next to their
implementations; result records were grouped in a `record` package by *kind*
(`ExperimentScore`, `TrainingResult`), while `MoveResult` and `StepOutcome` lived next to the code
that produces them. Map loading was about to add five more types to `environment`.

## Decision

- Packages are organized **by feature**, not by kind of type.
- A contract (`I…` interface) lives in the same package as its implementations; there are no
  `interfaces` sub-packages.
- A result record lives in the package of the class that produces it: `ExperimentScore` in
  `experiment`, `TrainingResult` in `training`. The `record` package is removed.
- A sub-feature with several types of its own gets a sub-package: maze maps live in
  `environment.map` (`Cell`, `GridMap`, `Position`, `IMapLoader`, `TextMapLoader`).
- Tests mirror the main packages.

## Consequences

- Everything needed to understand or change a feature is in one place, and package-private
  visibility becomes usable when it helps.
- Moving a type is a breaking change for code outside the project; acceptable while Aura is in `0.x`
  and has no external users.
- New packages should be created for a feature, never for a kind of type (`records`, `utils`,
  `interfaces`).
