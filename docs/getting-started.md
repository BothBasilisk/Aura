# Getting started

## Requirements

| Tool | Version |
|---|---|
| JDK | 25 (the CI uses Eclipse Temurin 25) |
| Maven | 3.9 or newer |
| Git | any recent version |

No other dependency is needed: the only library is JUnit, which Maven downloads for the tests.

## Build and test

```bash
git clone https://github.com/BothBasilisk/Aura.git
cd Aura

mvn clean verify     # compile + run the whole test suite (same command as CI)
mvn test             # run the tests only
mvn -Dtest=TrainingTaskTest test                 # one test class
mvn -Dtest=AuraRuntimeTest#shouldInitializeInStoppedState test   # one test method
```

Test reports are written to `target/surefire-reports/`.

## Run the lifecycle walkthrough

`Main` walks through the runtime lifecycle and prints a check for each transition:

```bash
mvn clean compile
java -cp target/classes it.aura.Main
```

## Run a training through the runtime

```java
import it.aura.agent.QLearningIAgent;
import it.aura.environment.GridWorld;
import it.aura.experiment.ExperimentRunner;
import it.aura.experiment.ExperimentScore;
import it.aura.policy.RewardPolicy;
import it.aura.runtime.AuraRuntime;
import it.aura.task.TrainingTask;
import it.aura.training.TrainingManager;
import it.aura.training.TrainingResult;

GridWorld grid = new GridWorld();
QLearningIAgent agent = new QLearningIAgent(
        grid.getTotalStates(), grid.getTotalActions(),
        0.5,    // alpha: learning rate
        0.9,    // gamma: discount factor
        42L);   // seed: same seed, same result

TrainingManager manager = new TrainingManager(
        new ExperimentRunner(grid, agent, new RewardPolicy()),
        100,    // maxBlocks
        10,     // episodesPerBlock
        50,     // maxActions per episode
        2,      // consecutive successful validations needed to stop
        0.1);   // epsilon used while training

AuraRuntime aura = new AuraRuntime();
aura.start();

TrainingResult result = aura.executeTask(
        new TrainingTask("GridWorld training", manager, ExperimentScore::goalReached));

System.out.printf("passed=%s blocks=%d episodes=%d%n",
        result.passed(), result.totalBlocks(), result.totalEpisodes());

aura.shutdown();
```

To compare configurations fairly, repeat the run with several seeds and summarize the results
with `ConsoleReporter.printTrainingSummary(...)`.

## Tests

Tests live under `src/test/java`, mirroring the main packages, and use JUnit Jupiter
(including parameterized tests).

| Test class | Covers |
|---|---|
| `AuraRuntimeTest` | Lifecycle states, valid and invalid transitions, repeated tasks and lifecycles |
| `AuraRuntimeTaskExecutionTest` | `executeTask`: validation, result propagation, failure recovery |
| `PrintTaskTest` | Validation, output and return value of `PrintTask` |
| `TrainingTaskTest` | Validation and end-to-end GridWorld training through the runtime, with a fixed seed |
| `RandomIAgentTest` | Validation, coverage of all actions, reproducibility with a seed |

Conventions:

- method names read as behaviour: `shouldReturnToIdleAfterTaskFailure`;
- every test that involves randomness uses a fixed seed;
- training tests use small configurations so the suite stays fast;
- tests that redirect `System.out` declare a `@ResourceLock(Resources.SYSTEM_OUT)`.

## Continuous integration

The workflow [`.github/workflows/maven-ci.yml`](../.github/workflows/maven-ci.yml) runs
`mvn --batch-mode clean verify` on Ubuntu with Temurin JDK 25:

- on every push to any branch;
- on every pull request targeting `master`;
- on demand (`workflow_dispatch`).

A pull request is merged only when the CI is green.

## IDE

The project is a standard Maven project and opens directly in IntelliJ IDEA, Eclipse or VS Code.
Set the project SDK to JDK 25.
