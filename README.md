<div align="center">

# Aura

**A research agent that explores its world out of curiosity.**

[![CI](https://github.com/BothBasilisk/Aura/actions/workflows/maven-ci.yml/badge.svg?branch=master)](https://github.com/BothBasilisk/Aura/actions/workflows/maven-ci.yml)
![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Build](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven)
![Version](https://img.shields.io/badge/version-0.1.0-blue)
![Status](https://img.shields.io/badge/status-research%20prototype-lightgrey)

</div>

---

## About

Aura is a personal research project: building, step by step, an agent that **observes, experiments,
discovers the rules of the world it lives in and reuses them**, driven by intrinsic curiosity rather
than by an externally assigned reward alone.

Aura is **not a large language model** and is not built on top of one. Language may come later, as a
capability grounded in the agent's own experience, never as its core. The current foundation is
reinforcement learning in small, fully controlled environments, where every claim can be measured
across multiple seeds and checked with ablations.

Read more in [Vision](docs/vision.md).

## Status

| | |
|---|---|
| **Current version** | `0.1.0` — *Minimal runtime* |
| **What works today** | A runtime with an explicit lifecycle executes typed tasks; a task can train a tabular Q-learning agent on a GridWorld and return the training result |
| **Next milestone** | `0.2` — *First curiosity*: a novelty bonus that helps the agent find a hidden reward faster than ε-greedy exploration |

See the [Changelog](CHANGELOG.md) for what changed in each release and the [Roadmap](docs/roadmap.md)
for what comes next.

## Quick start

**Requirements:** JDK 25 and Maven 3.9+.

```bash
git clone https://github.com/BothBasilisk/Aura.git
cd Aura

# Compile and run the full test suite
mvn clean verify
```

Running a training task through the runtime:

```java
GridWorld grid = new GridWorld();
QLearningIAgent agent = new QLearningIAgent(
        grid.getTotalStates(), grid.getTotalActions(), 0.5, 0.9, 42L);
TrainingManager manager = new TrainingManager(
        new ExperimentRunner(grid, agent), 100, 10, 50, 2, 0.1);

AuraRuntime aura = new AuraRuntime();
aura.start();

TrainingResult result = aura.executeTask(
        new TrainingTask("GridWorld training", manager, ExperimentScore::goalReached));

System.out.println(result.passed());   // true once the agent reliably reaches the goal
aura.shutdown();
```

More in [Getting started](docs/getting-started.md).

## Project structure

```text
src/main/java/it/aura
├── runtime/         AuraRuntime and its lifecycle (STOPPED → IDLE → RUNNING)
├── task/            ITask<T> contract, PrintTask, TrainingTask
├── agent/           IAgent contract, Q-learning agent, seeded random baseline
├── environment/     IEnvironment contract, GridWorld, Corridor, MoveResult
│   └── map/         Maze maps: Cell, GridMap, Position, IMapLoader, TextMapLoader
├── policy/          IRewardPolicy, StepOutcome, base, curiosity and composite rewards
├── experiment/      ExperimentRunner (agent ↔ environment episode loop), ExperimentScore
├── training/        TrainingManager (block training with early stopping), TrainingResult
└── reporting/       ConsoleReporter (human-readable summaries)
```

Packages are organized **by feature**: each contract (`I…` interface) lives next to its
implementations, and each result record lives next to the class that produces it. Tests mirror the
same packages. Maze maps are resources in `src/main/resources/maps/`.

The design is described in [Architecture](docs/architecture.md).

## Roadmap

Every version closes on an **observable, measurable result**, not on "component written".

| Version | Theme | Closes when |
|:---:|---|---|
| **0.1** ✅ | Minimal runtime | The runtime runs a GridWorld RL training as a task, with green tests |
| 0.2 | First curiosity | Over 10+ seeds the curious agent finds a hidden reward before ε-greedy; removing the bonus removes the advantage |
| 0.3 | Representation & generalization | The agent solves never-seen maps better than a random agent |
| 0.4 | World model + curiosity as surprise | Learns with less experience thanks to the model and is not captivated by noise |
| 0.5 | Rule discovery | Discovers a rule and applies it in a new map |
| 0.6 | Persistent memory & neural networks | A rule learned yesterday speeds up today's task |
| 0.7 | Grounded language | Executes new instructions composed of known words |
| 0.8 | Controlled autonomy | Defined in observable terms before it starts |
| **1.0** | Aura 1.0 | Explores a new environment with no task, discovers, remembers and reuses a rule |

Full details in [Roadmap](docs/roadmap.md).

## Documentation

| Page | Contents |
|---|---|
| [Vision](docs/vision.md) | Why Aura exists, what it is and is not, research principles |
| [Architecture](docs/architecture.md) | Runtime, tasks, agents, environments, training loop |
| [Getting started](docs/getting-started.md) | Build, test, run, continuous integration |
| [Roadmap](docs/roadmap.md) | Versions 0.1 → 1.0 and their closing criteria |
| [Development workflow](docs/development.md) | Branching, commits, pull requests, releases, documentation rules |
| [Decision records](docs/adr/README.md) | Architectural decisions and their rationale |
| [Changelog](CHANGELOG.md) | Release history |

## Author

Developed by **Riccardo** ([@BothBasilisk](https://github.com/BothBasilisk)).

## License

No license has been granted at this time: all rights reserved.
