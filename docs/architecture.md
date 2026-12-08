# Architecture

This page describes the architecture of Aura as of version **0.1.0**.

- [Overview](#overview)
- [Runtime](#runtime)
- [Tasks](#tasks)
- [Learning core](#learning-core)
  - [Agents](#agents)
  - [Environments](#environments)
  - [Rewards](#rewards)
  - [Experiments](#experiments)
  - [Training](#training)
- [Results and reporting](#results-and-reporting)
- [Design rules](#design-rules)
- [Known limitations](#known-limitations)

## Overview

Aura has two layers:

- the **runtime layer** (`runtime`, `task`) controls *what* Aura is doing and *when*: it owns a
  lifecycle and executes one task at a time;
- the **learning core** (`agent`, `environment`, `policy`, `experiment`, `training`) is where the
  agent interacts with a world and learns from it.

`TrainingTask` is the bridge: it wraps a training run of the learning core as a task that the
runtime can execute.

```mermaid
flowchart LR
    subgraph Runtime layer
        R[AuraRuntime] -->|executeTask| T["ITask#lt;T#gt;"]
        T -.-> PT[PrintTask]
        T -.-> TT[TrainingTask]
    end
    subgraph Learning core
        TM[TrainingManager] --> ER[ExperimentRunner]
        ER --> A[IAgent]
        ER --> E[IEnvironment]
        ER --> RP[IRewardPolicy]
        RP -.-> DRP[RewardPolicy]
    end
    TT -->|startTraining| TM
    TM -->|TrainingResult| TT
```

## Runtime

`AuraRuntime` is a small state machine with three states, defined in `RuntimeState`:

| State | Meaning |
|---|---|
| `STOPPED` | The runtime is off. Initial state. |
| `IDLE` | The runtime is on and ready to accept a task. |
| `RUNNING` | The runtime is executing a task. |

```mermaid
stateDiagram-v2
    [*] --> STOPPED
    STOPPED --> IDLE: start()
    IDLE --> RUNNING: startTask()
    RUNNING --> IDLE: completeTask()
    IDLE --> STOPPED: shutdown()
```

Every transition not shown above is rejected with an `IllegalStateException` and leaves the state
unchanged (fail fast). For example, `shutdown()` while `RUNNING` is refused: a task must finish
first. The runtime can be restarted after a shutdown and can run any number of tasks per
lifecycle.

### Executing a task

`<T> T executeTask(ITask<T> task)` is the normal way to run work:

```mermaid
sequenceDiagram
    participant C as Caller
    participant R as AuraRuntime
    participant T as ITask#lt;T#gt;
    C->>R: executeTask(task)
    R->>R: validate (null → IllegalArgumentException)
    R->>R: startTask()  IDLE → RUNNING (otherwise IllegalStateException)
    R->>T: execute()
    T-->>R: result (or exception)
    R->>R: completeTask()  RUNNING → IDLE (always, in finally)
    R-->>C: result (or the same exception, unchanged)
```

Guarantees:

- a `null` task is rejected with `IllegalArgumentException`, before any state change;
- a task is accepted only in `IDLE`; otherwise `IllegalStateException` and the task never runs;
- while the task executes, the runtime is `RUNNING`;
- the runtime **always returns to `IDLE`**, whether the task succeeds or throws;
- a task failure is propagated to the caller **unchanged** (same exception instance);
- the task's typed result is returned to the caller.

The manual transitions `startTask()` and `completeTask()` remain public; `executeTask` is built on
top of them.

## Tasks

A task is a named unit of work that produces a typed result:

```java
public interface ITask<T> {
    String getName();
    T execute();
}
```

| Implementation | Result type | What it does |
|---|---|---|
| `PrintTask` | `Void` | Prints a message to standard output and returns `null` |
| `TrainingTask` | `TrainingResult` | Runs `TrainingManager.startTraining(rule)` and returns the result |

Both implementations validate their constructor arguments and throw `IllegalArgumentException` on
invalid input: the name must not be `null` or blank, `PrintTask`'s message must not be `null`,
`TrainingTask`'s manager and validation rule must not be `null`.

The rationale for a generic task is recorded in [ADR 0002](adr/0002-generic-typed-tasks.md).

## Learning core

### Agents

```java
public interface IAgent {
    void learn(int state, int action, double reward, int nextState, boolean done);
    int chooseAction(int state, double epsilon);
}
```

| Agent | Behaviour |
|---|---|
| `QLearningIAgent` | Tabular Q-learning with ε-greedy action selection. Ties between best actions are broken at random. |
| `RandomIAgent` | Baseline: always chooses uniformly among all actions and never learns. |

Both agents take a **seed** in their constructor, so every run is reproducible, and both validate
their arguments (`totalStates > 0`, `totalActions > 0`, `0 ≤ ε ≤ 1`, valid state index).

The Q-learning update is the standard one:

```text
Q(s, a) ← Q(s, a) + α · ( r + γ · max_a' Q(s', a') − Q(s, a) )
```

where the future term is `0` when the transition is terminal (`done = true`).
`α` (learning rate) must be in `(0, 1]` and `γ` (discount) in `[0, 1]`.

### Environments

```java
public interface IEnvironment {
    void reset();
    int getCurrentState();
    int getTotalStates();
    int getTotalActions();
    boolean move(int action);
    boolean isGoalReached();
    MoveResult executeAction(int action);
}
```

`executeAction` returns a `MoveResult(boolean moved, boolean bonusJustCollected)`, which separates
*what happened in this transition* from the reward calculation.

#### GridWorld

The reference environment is a fixed 7 × 9 grid:

```text
W W W W W W W W W
W S E E E E E F W
W E W W W W W E W
W E E E B E E E W
W W W W E W W W W
W W W W E W W W W
W W W W W W W W W
```

| Symbol | Meaning |
|---|---|
| `W` | Wall: moving into it fails |
| `S` | Start, at row 1, column 1 |
| `E` | Empty walkable cell |
| `F` | Finish (goal) |
| `B` | One-time bonus |

- **Actions:** `0` up, `1` down, `2` left, `3` right.
- **Paths:** a short path (6 moves right) and a longer path through the bonus. A dead-end corridor
  below the bonus makes the choice non-trivial.
- **State encoding:** the position alone is not enough once a one-time bonus exists (the same cell
  has a different future before and after collecting it), so the state includes that bit:

  ```text
  physicalState = row × 9 + column        (0 … 62)
  state         = physicalState + (bonusCollected ? 63 : 0)
  totalStates   = 126
  ```

  `reset()` returns the agent to the start and clears `bonusCollected`.

#### Corridor

`Corridor` is the first, one-dimensional environment (actions: `0` advance, `1` retreat) used in
the earliest experiments. It is kept as a minimal environment for tests and comparisons.

### Rewards

The reward of each step is computed by an `IRewardPolicy`, deliberately separated from both the
agent and the environment. `ExperimentRunner` receives the policy in its constructor, so the
reward can be changed without touching the runner (for example to add a curiosity bonus).

```java
public interface IRewardPolicy {
    double calculateReward(StepOutcome outcome);
}

public record StepOutcome(boolean moved, boolean goalReached, boolean bonusJustCollected,
                          int nextState) {}
```

`StepOutcome` describes what the environment produced in response to the action. `nextState` is
the state the agent arrived in after the step, so a policy can reason about *where* the agent went
(for example how often a state has been visited). A policy that keeps such internal counts should
be created anew for each independent run (each seed).

Implementations:

- `RewardPolicy`, the default task reward (table below); it ignores the arrival state.
- `CuriosityRewardPolicy(β)`, a count-based exploration bonus `β / √n`, where `n` is the number of
  visits to `nextState` counted by this instance (the first visit counts as `n = 1`). `β = 0` turns
  it off; negative, `NaN` and infinite values are rejected.
- `CompositeRewardPolicy(List<IRewardPolicy>)`, which sums its policies; it is itself an
  `IRewardPolicy`, so composites can be nested and injected like any other policy.

Typical curious setup, one new instance per seed:

```java
IRewardPolicy reward = new CompositeRewardPolicy(List.of(
        new RewardPolicy(),
        new CuriosityRewardPolicy(beta)));
```

Default task reward (`RewardPolicy`):

| Event | Reward |
|---|---:|
| Goal reached | +10 |
| Successful, non-terminal move | −1 |
| Blocked move (wall) | −2 |
| Bonus collected for the first time (added to the move reward) | +8 |

Whether a bonus counts only once is the environment's responsibility (`bonusJustCollected`), not
the policy's.

### Experiments

`ExperimentRunner` couples one `IEnvironment` with one `IAgent` and runs episodes:

```text
reset the environment
while the goal is not reached and steps < maxActions:
    state       ← environment.getCurrentState()
    action      ← agent.chooseAction(state, ε)
    result      ← environment.executeAction(action)
    nextState   ← environment.getCurrentState()
    goalReached ← environment.isGoalReached()
    reward      ← rewardPolicy.calculateReward(StepOutcome(result.moved, goalReached,
                                                     result.bonusJustCollected, nextState))
    if learning: agent.learn(state, action, reward, nextState, goalReached)
return ExperimentScore(totalScore, goalReached, totalSteps, actions)
```

`startExperiment(maxActions, episodes, toLearn, ε)` runs several episodes and returns their scores.

### Training

`TrainingManager` trains in **blocks** and stops early once the learned policy is reliable:

```mermaid
flowchart TD
    S([start]) --> B[Training block: episodesPerBlock episodes, learning on, ε]
    B --> V[Validation: episodesPerBlock episodes, learning off, ε = 0]
    V --> Q{All episodes satisfy the validation rule?}
    Q -- yes --> I[consecutive successes + 1]
    Q -- no --> Z[consecutive successes = 0]
    I --> D{consecutive successes = consecutiveSuccess?}
    D -- yes --> P([TrainingResult passed = true])
    D -- no --> M{blocks = maxBlocks?}
    Z --> M
    M -- no --> B
    M -- yes --> F([TrainingResult passed = false])
```

- The **validation rule** is a `Predicate<ExperimentScore>` passed to `startTraining`, so the same
  manager can be validated against different criteria, for example
  `score -> score.goalReached() && score.totalSteps() == 6` (shortest path).
- The rule only decides *when to stop*; it does not change the reward or what the agent optimizes.
- `TrainingResult.totalEpisodes` counts training episodes only (`blocks × episodesPerBlock`), not
  validation episodes.
- Calling `startTraining` twice on the same manager continues from the already learned Q-table.
  For independent runs, build a new environment, agent, runner and manager each time.

## Results and reporting

| Type | Fields |
|---|---|
| `ExperimentScore` (record) | `totalScore`, `goalReached`, `totalSteps`, `actions` |
| `TrainingResult` (record) | `totalBlocks`, `totalEpisodes`, `passed` |

`ConsoleReporter` turns these results into human-readable summaries (success rate, average steps
per success, average reward, episodes until early stop across independent runs, optimality rate).
It never influences learning, and it formats numbers with `Locale.ROOT` for reproducible output.

## Design rules

- **Single responsibility.** Environment (world dynamics), reward policy (what is good), agent
  (how to act and learn), runner (episode loop), manager (training schedule) and reporter (output)
  are separate classes.
- **Program to contracts.** The runner depends on `IAgent` and `IEnvironment`; the runtime depends
  on `ITask<T>`.
- **Fail fast.** Constructors and methods validate their input and reject invalid states with
  `IllegalArgumentException` / `IllegalStateException`.
- **Determinism.** Randomness is always seeded, so a test or experiment can be repeated exactly.
- **Minimal runtime.** Plain Java, one task at a time, no frameworks, threads, REST or database
  until a concrete need appears. See [ADR 0001](adr/0001-plain-java-minimal-runtime.md).

## Known limitations

These are known and accepted at version 0.1; most are scheduled on the [roadmap](roadmap.md).

- States are plain integer indices, so nothing learned on one map transfers to another. Feature-based
  states are planned for 0.3.
- The Q-table also allocates entries for walls and unreachable combinations; accepted for simplicity.
- An episode cut by `maxActions` is not treated as terminal in the update (only reaching the goal
  is). The distinction between termination and truncation will be revisited when the episode model
  changes.
- `Main` is currently a console walkthrough of the runtime lifecycle, not an application entry point.
