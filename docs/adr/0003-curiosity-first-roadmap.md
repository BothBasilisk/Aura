# 0003. A curiosity-first roadmap with observable milestones

- **Status:** Accepted
- **Date:** 2026-12-07

## Context

Aura's goal is an agent that explores out of curiosity and discovers rules, not a language model.
An earlier plan kept runtime work and research on separate tracks and placed curiosity late,
which risked the runtime absorbing most of the effort and milestones being measured as
"component written".

## Decision

- Organize development as versions `0.1` to `0.8`, each closed by an **observable, measurable
  result** (see the [roadmap](../roadmap.md)).
- Bring **curiosity forward to 0.2**, in its cheapest tabular form (a novelty bonus), compared with
  ε-greedy across 10+ seeds with an ablation.
- Make **generalization explicit in 0.3** (feature-based states, random maps, train/test split)
  before introducing neural networks.
- Build the **world model and curiosity together in 0.4** (curiosity as prediction error).
- Introduce new methods **in pairs, only when a concrete problem requires them**, with a shared
  representation and an ablation of each component.
- Language comes late (0.7), **grounded in experience**; Aura never becomes an LLM.
- Define **Aura 1.0** in observable terms: in a never-seen environment with no task, it explores
  out of curiosity, discovers and states a rule, remembers it across sessions and reuses it,
  measured across seeds against a version without curiosity.
- At each closed version, align `pom.xml` and tag `v0.x` on `master`.

## Consequences

- Progress is judged by experiments, not by lines of code.
- Every new capability needs a baseline, multiple seeds and an ablation before it is considered
  useful.
- The runtime stays minimal and serves the research.
