# Vision

## In one sentence

Aura is an agent that **explores its world out of curiosity**: it observes, runs its own
experiments, discovers the rules of its environment and reuses them on new problems.

## Why Aura exists

Aura is a personal research and engineering project. It exists to study, from first principles and
with code written by hand, how an artificial agent can move from *learning a policy for one task* to
*understanding the rules of a world well enough to reuse them*.

The long-term research interests include:

- learning without a single predefined end goal;
- intrinsic curiosity and active exploration, beyond random (ε-greedy) moves;
- discovering, formulating and testing rules and hypotheses;
- persistent memory, so that experience accumulates across sessions;
- the cooperation of several methods (reinforcement learning, world models, symbolic rules,
  planning) rather than a single paradigm.

These are research goals, not claims about the current system. Today Aura is a tabular
reinforcement-learning agent on small, fully observable grids.

## What Aura is not

- **Not a large language model**, and not a wrapper around one. Text generation is not the
  definition of Aura's intelligence. Language is planned late (version 0.7) as a capability
  *grounded* in what the agent has experienced, never as its core.
- **Not a chatbot or an assistant product.**
- **Not a promise of general intelligence.** Each version is defined by a narrow, measurable
  result.

## Research principles

These principles apply to every experiment and every feature:

1. **Observable milestones.** A version is finished when a measurable behaviour is demonstrated,
   not when a component is written.
2. **Multiple seeds.** Results are reported across many independently seeded runs, never from a
   single lucky run.
3. **Baselines.** Every capability is compared against a simpler baseline (for example a random
   agent or plain ε-greedy exploration).
4. **Ablation.** A component earns its place only if removing it removes the benefit.
5. **Reproducibility.** Every source of randomness is seeded and injectable.
6. **One new method at a time.** A new technique is introduced only when a concrete problem shows
   that the current one is not enough.
7. **Honest claims.** Robustness across seeds is not generalization; a learned policy is not
   understanding. Results are described for exactly what they show.

## Engineering principles

- Plain, readable Java; no frameworks until a real need appears.
- SOLID design and small, focused classes with clear contracts.
- Fail fast: invalid arguments and invalid states raise exceptions immediately.
- Tests before merge, continuous integration on every push.
- Small, focused commits and pull requests, each reviewed before it reaches `master`.

## Where this leads

The target for **Aura 1.0** is an agent that, placed in a never-seen environment with no assigned
task, chooses what to explore, discovers a hidden rule, states it explicitly, remembers it between
sessions and reuses it to solve a later task faster, all measured across seeds against a version
without curiosity. See the [Roadmap](roadmap.md).
