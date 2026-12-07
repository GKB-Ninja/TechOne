# TDD log

Every Feature card records at least one Red–Green–Refactor cycle here (working agreement, "TDD evidence"). The assignment asks for at least max(5, team size) cycles across the project, with every member in at least one. These are examples of the process, not a limit on testing.

How to record a cycle:

1. Write the test for the missing behaviour and commit it. Run it and copy the failure output. This is the **Red** commit. Leave it on the card's branch, and don't delete that branch after merging, so the commit stays available as evidence. Each merge leaves `main` green.
2. Write the code that makes the test pass, commit, run the tests and copy the result. This is the **Green** commit.
3. Clean up if it helps and commit, keeping the tests green. This is the **Refactor** commit. If no refactoring was useful, say why.
4. Add a section below.

The Red failure has to come from the missing behaviour, not from the environment. A compile error from a class that doesn't exist yet is acceptable only if the next run fails on the assertion.

<!-- Copy this block for each cycle, newest at the top.

## <CARD-ID> <short test description>

- Who: (if paired, both names and who wrote the test and who wrote the code)
- Requirement / card:
- Test: <test class and method>
- Red: <commit link>
  ```
  <failure output>
  ```
  Why this failure shows the behaviour was missing:
- Green: <commit link>
  ```
  <passing output>
  ```
- Refactor: <commit link, or "none needed because …">
-->