# Roadmap

Aura grows one research milestone at a time. Each `0.x` version closes on an **observable result**,
checked with tests and, from 0.2 on, measured across multiple seeds against a baseline, with an
ablation of the new component.

There are no deadlines: a version is finished when its closing criterion is met.

## Overview

| Version | Theme | Status | Closes when |
|:---:|---|---|---|
| **0.1** | Minimal runtime | ✅ Released | The runtime runs a GridWorld RL training as a task, with green tests |
| **0.2** | First curiosity | Next | Over 10+ seeds the curious agent finds a hidden reward before ε-greedy; removing the bonus removes the advantage |
| **0.3** | Representation & generalization | Planned | The agent solves never-seen maps better than a random agent |
| **0.4** | World model + curiosity as surprise | Planned | Learns with less experience thanks to the model, and is not captivated by noise |
| **0.5** | Rule discovery | Planned | Discovers a rule and applies it in a new map |
| **0.6** | Persistent memory & neural networks | Planned | A rule learned yesterday speeds up today's task |
| **0.7** | Grounded language | Planned | Executes new instructions composed of known words |
| **0.8** | Controlled autonomy | Planned | To be defined in observable terms before work starts |
| **1.0** | Aura 1.0 | Goal | See [definition](#aura-10) |

## 0.1 — Minimal runtime ✅

A minimal runtime that can execute work, and a first task that runs a learning experiment.

- Runtime lifecycle (`STOPPED`, `IDLE`, `RUNNING`) with fail-fast transitions.
- JUnit test suite and continuous integration.
- Generic `Task<T>` model, `PrintTask`.
- Task execution through the runtime, with automatic transitions and failure recovery.
- Seeded `RandomIAgent` choosing among all actions.
- `TrainingTask`: a GridWorld Q-learning training executed as a runtime task.

Released as `0.1.0`. See the [changelog](../CHANGELOG.md#010---2026-12-08).

## 0.2 — First curiosity

The agent receives an intrinsic reward for visiting what it has not seen yet.

- Make `RewardPolicy` replaceable from outside the experiment runner.
- Novelty bonus on rarely visited states (tabular curiosity, e.g. inversely proportional to the
  visit count).
- A larger maze with a hidden reward; comparison with plain ε-greedy across 10+ seeds, with an
  ablation of the bonus.

## 0.3 — Representation & generalization

With an integer state index nothing can transfer between maps; this version removes that limit.

- States described by features (position, nearby walls, objects…) instead of an index.
- Randomly generated maps, split between training and test.
- Linear function approximation instead of the Q-table.

## 0.4 — World model + curiosity as surprise

- The agent learns how the world changes after each action (a transition model).
- The model is used for planning and as curiosity: the intrinsic reward becomes the prediction error.
- A control environment with a random cell verifies that noise does not hold the agent's attention.
- First pairing of methods: reinforcement learning + world model.

## 0.5 — Rule discovery

- Environments with hidden rules, e.g. "the key opens the door" or "blue cells are dangerous".
- Learned rules are extracted in an explicit, verifiable form: the first symbolic component.

## 0.6 — Persistent memory & neural networks

- Knowledge and rules are saved between sessions, tagged with the environment and agent
  configuration they come from.
- Neural networks are introduced only where features are no longer enough.
- The boundary between the Java runtime and the training stack is decided here.

## 0.7 — Grounded language

- Commands and descriptions tied to the grid world (e.g. "take the bonus, then go to the exit"),
  not free-form text.
- Language is an added capability grounded in experience, **not** the core of Aura.

## 0.8 — Controlled autonomy

- A richer console, a continuous loop, and "free time" in which Aura chooses what to explore.
- Reasoning and self-assessment build on 0.4 and 0.5, with safety and human control in place.
- The closing criterion will be written in observable terms before the work begins.

## Aura 1.0

Aura 1.0 is reached when, placed in a **new, never-seen environment with no assigned task**, the agent:

1. chooses by itself what to explore, driven by curiosity;
2. discovers at least one hidden rule and states it explicitly;
3. remembers the rule from one session to the next;
4. reuses it to solve a later task faster;
5. and all of the above is measured across multiple seeds against a version without curiosity
   (ablation).

Language (0.7) is not required for 1.0.

## Versioning

- Each `0.x` version maps to one milestone above. Fixes after a release become `0.x.1`, `0.x.2`, …
- When a version closes, `<version>` in `pom.xml` is aligned (e.g. `0.1.0`) and a Git tag `v0.x` is
  created on `master`. See [Development workflow › Releases](development.md#releases).
