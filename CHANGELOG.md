# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
While Aura is in `0.x`, each minor version corresponds to one research milestone of the
[roadmap](docs/roadmap.md).

## [Unreleased]

### Added
- Project documentation: README, `docs/` (vision, architecture, getting started, roadmap,
  development workflow, architecture decision records) and this changelog.
- `CuriosityRewardPolicy`: a count-based curiosity bonus `β / √n`, where `n` is the number of
  visits to the state the agent arrived in. `β = 0` turns it off; negative, `NaN` and infinite
  values are rejected. Visit counts belong to the instance, so each independent run uses a new one.
- `CompositeRewardPolicy`: sums a list of reward policies (e.g. base reward + curiosity). The list
  is copied defensively and is immutable; an empty composite returns `0.0`.
- Maze maps for the curiosity experiment in `src/main/resources/maps/` and a text map loader
  (`environment.map`: `Cell`, `GridMap`, `Position`, `IMapLoader`, `TextMapLoader`) with clear
  errors (line and column) for malformed maps.

### Changed
- The reward policy is now injectable: `IRewardPolicy` with `calculateReward(StepOutcome)`,
  where `StepOutcome` also carries the state the agent arrived in. `ExperimentRunner` receives
  the policy in its constructor and rejects `null` arguments. The default `RewardPolicy` keeps
  the same reward values, so training results are unchanged.
- Rewards are now `double` (`IRewardPolicy.calculateReward` and `ExperimentScore.totalScore`), so
  fractional bonuses are not truncated. Reward values and training results are unchanged.
- The task interface is renamed from `Task` to `ITask`, consistent with `IAgent`, `IEnvironment`
  and `IRewardPolicy`.
- Packages are organized by feature ([ADR 0004](docs/adr/0004-packages-by-feature.md)):
  `IAgent` and `IEnvironment` move out of their `interfaces` sub-packages, `ExperimentScore` moves to
  `experiment` and `TrainingResult` to `training`, and the `record` package is removed.
- `QLearningIAgent` and `RandomIAgent` are renamed to `QLearningAgent` and `RandomAgent`: the `I`
  prefix is reserved for interfaces.

### Fixed
- `TrainingManager` now rejects a `null` experiment runner at construction time with
  `IllegalArgumentException`, instead of failing later with a `NullPointerException` when
  training starts.

## [0.1.0] - 2026-12-08

*Minimal runtime.* The runtime runs a GridWorld reinforcement-learning training as a task,
with a green test suite.

### Added
- `AuraRuntime` with an explicit lifecycle (`STOPPED`, `IDLE`, `RUNNING`) and fail-fast
  rejection of invalid transitions ([#1](https://github.com/BothBasilisk/Aura/pull/1)).
- JUnit 6 test suite and a GitHub Actions workflow that builds and tests every push and every
  pull request to `master` ([#2](https://github.com/BothBasilisk/Aura/pull/2)).
- `Task` contract and `PrintTask`, the first concrete task
  ([#3](https://github.com/BothBasilisk/Aura/pull/3)).
- `AuraRuntime.executeTask(Task)`: runs a task inside the lifecycle, always returns to `IDLE`
  and propagates task failures unchanged ([#4](https://github.com/BothBasilisk/Aura/pull/4)).
- `TrainingTask`, which runs a `TrainingManager` training as a runtime task and returns its
  `TrainingResult` ([#6](https://github.com/BothBasilisk/Aura/pull/6)).

### Changed
- `Task` is now generic (`Task<T>` with `T execute()`), and `executeTask` returns the task's
  typed result; `PrintTask` implements `Task<Void>`
  ([#6](https://github.com/BothBasilisk/Aura/pull/6)).
- Maven project version set to `0.1.0` ([#7](https://github.com/BothBasilisk/Aura/pull/7)).

### Fixed
- CI pull-request trigger now targets the `master` branch.
- `RandomIAgent` now chooses among all available actions and accepts a seed for reproducible
  runs ([#5](https://github.com/BothBasilisk/Aura/pull/5)).
- Typos in validation messages and comments
  ([#5](https://github.com/BothBasilisk/Aura/pull/5), [#6](https://github.com/BothBasilisk/Aura/pull/6)).

### Pre-0.1 foundations
The reinforcement-learning core that 0.1 builds on was developed before versioning started:
the `IAgent` / `IEnvironment` contracts, tabular `QLearningIAgent`, `Corridor` and `GridWorld`
environments, `RewardPolicy`, `ExperimentRunner`, `TrainingManager` with validation-based
early stopping, and `ConsoleReporter`.

[Unreleased]: https://github.com/BothBasilisk/Aura/compare/v0.1...HEAD
[0.1.0]: https://github.com/BothBasilisk/Aura/releases/tag/v0.1
