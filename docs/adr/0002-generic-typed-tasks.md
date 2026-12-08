# 0002. Generic typed tasks executed by the runtime

- **Status:** Accepted
- **Date:** 2026-12-08
- **Note:** the interface was renamed from `Task` to `ITask` in 0.2, for consistency with
  `IAgent`, `IEnvironment` and `IRewardPolicy`. The decision is unchanged.

## Context

The runtime needs to execute heterogeneous work: printing a message, and running a training that
produces a `TrainingResult`. A task returning `void` would force results to be passed through side
channels, and the runtime must stay consistent when a task fails.

## Decision

- A task is `ITask<T>` with `String getName()` and `T execute()`.
- `AuraRuntime` exposes `<T> T executeTask(ITask<T> task)`, which:
  - rejects `null` with `IllegalArgumentException`;
  - accepts a task only in `IDLE` (otherwise `IllegalStateException`);
  - moves to `RUNNING`, executes, and returns to `IDLE` in a `finally` block;
  - returns the task's result and propagates any task exception unchanged.
- Tasks without a meaningful result implement `ITask<Void>` and return `null` (`PrintTask`).
- Learning is exposed as `TrainingTask implements ITask<TrainingResult>`, which delegates to
  `TrainingManager.startTraining(validationRule)`.
- The manual transitions `startTask()` / `completeTask()` remain public.

## Consequences

- Callers get typed results without casts, and new task types need no runtime changes.
- A failing task can never leave the runtime stuck in `RUNNING`.
- The runtime still executes one task at a time, synchronously; concurrency would require a new
  decision.
