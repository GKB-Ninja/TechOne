# Saved CI test reports

GitHub deletes a run's artifacts when their retention period ends. Until SETUP-04 that period was 30 days, and raising it doesn't extend runs that already happened. So the raw test reports of the runs linked in the [CI evidence log](../../ci.md#ci-evidence-log) are kept here, downloaded on 2026-12-16 before they expired.

Each folder holds the files of one run's `test-reports-<sha>` artifact (the Surefire XML and text reports), unchanged.

| Folder | Run | Evidence log row | Result in the reports | Artifact |
|---|---|---|---|---|
| [run-46081071299](run-46081071299/) | [46081071299](https://github.com/GKB-Ninja/TechOne/actions/runs/46081071299) | 2026-11-28, PR #24, controlled failure (D-01) | `BuildSetupTest`: 1 test, 1 failure | `test-reports-fb875b7dd843cab583afa2c27c344d139b390fb7` |
| [run-46083477894](run-46083477894/) | [46083477894](https://github.com/GKB-Ninja/TechOne/actions/runs/46083477894) | 2026-11-28, PR #24, undo of the controlled failure (D-01) | `BuildSetupTest`: 1 test, 0 failures | `test-reports-275ff732be8c23b4c876c7ed580fc5c7f0681b9d` |
| [run-49016270364](run-49016270364/) | [49016270364](https://github.com/GKB-Ninja/TechOne/actions/runs/49016270364) | 2026-12-12, PR #41, TDD Red (D-02) | 10 tests, 1 failure (`CatalogHandlerTest`) | `test-reports-3d51498984e67b4fe11046f390159e187ae84499` |
| [run-49016786022](run-49016786022/) | [49016786022](https://github.com/GKB-Ninja/TechOne/actions/runs/49016786022) | 2026-12-12, PR #41, TDD Red (D-02) | 10 tests, 1 failure (`CatalogHandlerTest`) | `test-reports-e2992a6d94510bffd6f1f7c6806e77a0fd02f888` |
| [run-49016892671](run-49016892671/) | [49016892671](https://github.com/GKB-Ninja/TechOne/actions/runs/49016892671) | 2026-12-12, PR #41, TDD Green (D-02) | 10 tests, 0 failures | `test-reports-9b6a9bd4e3003fa4c64a69a1a76cc9d1f365c5e0` |

The hash in an artifact's name is not the commit in the evidence log. On a pull request, CI tests the PR merged into `main` (a temporary merge commit), and the artifact is named after that merge commit. The evidence log names the PR branch's own commit.
