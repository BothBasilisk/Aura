# Development workflow

How changes reach `master`. Aura is developed by its author; these rules keep the history clean,
reviewable and easy to learn from.

## Principles

- **Discuss, then build.** Before a feature is written, its design is discussed until it is clear:
  contract, edge cases, failure behaviour, tests.
- **One change at a time.** Each branch does one thing.
- **SOLID and fail fast.** Small classes with one responsibility, programming to interfaces,
  immediate rejection of invalid input and invalid states.
- **Tests before merge.** Every behaviour change comes with tests; CI must be green.
- **Clear names.** Classes, methods and tests say what they do.

## Branches

`master` is the stable branch. All work happens on short-lived branches created from an
up-to-date `master` and merged through a pull request.

| Prefix | Use | Example |
|---|---|---|
| `feature/` | New capability | `feature/runtime-task-execution` |
| `fix/` | Bug fix | `fix/random-agent-actions` |
| `test/` | Tests or test infrastructure only | `test/runtime-lifecycle` |
| `docs/` | Documentation only | `docs/project-documentation` |
| `chore/` | Build, release, maintenance | `chore/release-0.1` |

Branches are deleted after merge.

## Commits

Commits follow [Conventional Commits](https://www.conventionalcommits.org/):

```text
<type>(<scope>): <imperative summary in lower case>
```

| Type | When |
|---|---|
| `feat` | New behaviour |
| `fix` | Bug fix |
| `refactor` | Code change with no behaviour change |
| `test` | Adding or changing tests |
| `docs` | Documentation only |
| `build` | Build system or dependencies |
| `ci` | Continuous integration |
| `chore` | Maintenance, releases |

Common scopes: `runtime`, `task`, `agent`, `environment`, `training`, `release`.

Examples from the history:

```text
feat(runtime): execute tasks through the runtime lifecycle
fix(agent): choose among all actions with a seeded generator
test(task): cover training task execution through the runtime
```

Commits are small and focused: implementation and tests are usually separate commits on the same
branch.

## Pull requests

- Target: `master`.
- Title in Conventional Commits form, in English.
- Description with these sections:

  ```markdown
  ## Summary
  ## Changes
  ## Tests
  ## Notes
  ```

- Any deviation from an agreed design is called out explicitly in the description.
- Merge only with green CI.

## Documentation

Documentation is part of the change, not a follow-up:

- a PR that changes behaviour or a public API updates [Architecture](architecture.md) and, if
  relevant, [Getting started](getting-started.md);
- a PR that changes a convention updates this page;
- every user-visible change adds a line under `[Unreleased]` in the [Changelog](../CHANGELOG.md);
- a significant architectural decision gets a new [decision record](adr/README.md);
- when a milestone closes, [Roadmap](roadmap.md) and the README status are updated.

## Releases

When the closing criterion of a version is met and its last PR is merged:

1. Open a `chore/release-0.x` PR that sets `<version>` in `pom.xml` (e.g. `0.1.0`) and moves the
   `[Unreleased]` changelog entries under the new version.
2. Merge it.
3. Tag `master`: `git tag -a v0.x -m "Aura 0.x" && git push origin v0.x`.
4. Optionally publish a GitHub Release from the tag, using the changelog entry as notes.

Patch releases (`0.x.1`, …) follow the same steps.
