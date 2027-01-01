# Dependency map

An arrow means the card on the left has to be Done before the card on the right can go to Ready.

Last updated by REPORT-02, the last card: every card is Done; no arrow changed. Before that by RELEASE-01 (2026-12-30): UI-02 is Done; no arrow changed. Before that by UI-02 (2026-12-30): UI-01 is Done, and `scope.md` and the SRS include both pages (change CH-3); no arrow changed. Before that by NOTES-2026-12-29 (2026-12-30): UI-01 and UI-02 are back, and RELEASE-01 waits for UI-02 again ([Week 6 notes](weekly-notes.md#week-6-2026-12-29), "After the check"). Before that by REQUIREMENTS-02 (2026-12-27): UI-01 and UI-02 deferred, so RELEASE-01 no longer waits for UI-02 ([scope.md](scope.md#if-we-run-out-of-time)). Before that by SCOPE-01 (2026-12-13): REPORT-01 removed, UI-01 and UI-02 added.

SETUP-01, KANBAN-01, KANBAN-02 and KANBAN-03 have no dependencies either way, so they aren't in the chart.

```mermaid
flowchart LR
  %% requirements and design
  REQ01[REQUIREMENTS-01 Client and first interview] --> REQ03[REQUIREMENTS-03 Second technique and scenarios]
  REQ01 --> REQ02[REQUIREMENTS-02 Requirements baseline]
  REQ03 --> REQ02
  SCOPE01[SCOPE-01 Scope, MVP, risks] --> REQ04[REQUIREMENTS-04 SRS, review, change log]
  REQ02 --> REQ04
  DES01[DESIGN-01 UML diagrams and architecture] --> REQ04

  %% product
  SETUP03[SETUP-03 Docker Compose] --> USER01[USER-01 Accounts and roles]
  SETUP03 --> CAT01[CATALOG-01 Product catalogue]
  CAT01 --> INV01[INVENTORY-01 Staff updates stock]
  USER01 --> INV01
  CAT01 --> ORD01[ORDER-01 Order within stock]
  USER01 --> ORD01
  ORD01 --> ORD02[ORDER-02 Two orders for the last unit]
  ORD01 --> ORD03[ORDER-03 Payment, delivery, order history]
  ORD03 --> RET01[RETURN-01 Request a return]
  REQ02 --> RET01
  RET01 --> RET05[RETURN-05 Return lifecycle and tracking]
  DES01 --> RET05
  RET05 --> RET03[RETURN-03 Approve or reject]
  RET03 --> RET04[RETURN-04 Restock]
  RET01 --> RET06[RETURN-06 Category return rules - change]
  REQ04 --> RET06

  %% browser pages (deferred on 2026-12-27, back on 2026-12-30)
  RET05 --> UI01[UI-01 Customer pages]
  UI01 --> UI02[UI-02 Staff pages]
  RET04 --> UI02
  INV01 --> UI02
  UI02 --> REL01

  %% delivery and testing
  SETUP02[SETUP-02 CI build and test] --> SETUP04[SETUP-04 Coverage and versioned image]
  SETUP03 --> SETUP04
  SETUP04 --> SETUP05[SETUP-05 Deploy to test environment]
  ORD01 --> TEST02[TEST-02 Defects and fault injection]
  RET04 --> TEST01[TEST-01 Acceptance, integration, NFR checks]
  ORD02 --> TEST01
  SETUP05 --> TEST01
  TEST01 --> REL01[RELEASE-01 Release, rollback, independent setup]
  RET06 --> REL01

  %% report
  REL01 --> REP02[REPORT-02 Final report]
  TEST02 --> REP02
```

## Same thing as a table

| Card | Blocked by | Blocks |
|---|---|---|
| SETUP-01 | nothing | nothing |
| SETUP-02 | nothing | SETUP-04 |
| SETUP-03 | nothing | USER-01, CATALOG-01, SETUP-04 |
| KANBAN-01 | nothing | nothing |
| KANBAN-02 | nothing | nothing |
| KANBAN-03 | nothing | nothing |
| REQUIREMENTS-01 | nothing | REQUIREMENTS-02, REQUIREMENTS-03 |
| SCOPE-01 | nothing | REQUIREMENTS-04 |
| REQUIREMENTS-03 | REQUIREMENTS-01 | REQUIREMENTS-02 |
| REQUIREMENTS-02 | REQUIREMENTS-01, REQUIREMENTS-03 | REQUIREMENTS-04, RETURN-01 |
| DESIGN-01 | nothing | REQUIREMENTS-04, RETURN-05 |
| REQUIREMENTS-04 | REQUIREMENTS-02, SCOPE-01, DESIGN-01 | RETURN-06 |
| USER-01 | SETUP-03 | INVENTORY-01, ORDER-01 |
| CATALOG-01 | SETUP-03 | INVENTORY-01, ORDER-01 |
| INVENTORY-01 | CATALOG-01, USER-01 | UI-02 |
| ORDER-01 | CATALOG-01, USER-01 | ORDER-02, ORDER-03, TEST-02 |
| ORDER-02 | ORDER-01 | TEST-01 |
| ORDER-03 | ORDER-01 | RETURN-01 |
| RETURN-01 | ORDER-03, REQUIREMENTS-02 | RETURN-05, RETURN-06 |
| RETURN-05 | RETURN-01, DESIGN-01 | RETURN-03, UI-01 |
| RETURN-03 | RETURN-05 | RETURN-04 |
| RETURN-04 | RETURN-03 | TEST-01, UI-02 |
| RETURN-06 | RETURN-01, REQUIREMENTS-04 | RELEASE-01 |
| UI-01 | RETURN-05 | UI-02 |
| UI-02 | UI-01, RETURN-04, INVENTORY-01 | RELEASE-01 |
| SETUP-04 | SETUP-02, SETUP-03 | SETUP-05 |
| SETUP-05 | SETUP-04 | TEST-01 |
| TEST-01 | RETURN-04, ORDER-02, SETUP-05 | RELEASE-01 |
| TEST-02 | ORDER-01 | REPORT-02 |
| RELEASE-01 | TEST-01, RETURN-06, UI-02 | REPORT-02 |
| REPORT-02 | RELEASE-01, TEST-02 | nothing |

RETURN-02 was merged into RETURN-01 on 2026-12-07 and is closed. REPORT-01 was closed as not planned on 2026-12-12 (no mid-project report to hand in), so it is no longer on the map.

## Critical path

USER-01 → ORDER-01 → ORDER-03 → RETURN-01 → RETURN-05 → RETURN-03 → RETURN-04 → TEST-01 → RELEASE-01 → REPORT-02

These 10 cards can only be done one after another, so if a slot opens up, they come first.

Two other paths are just as long, so a delay on them delays the release too:

- REQUIREMENTS-01 → REQUIREMENTS-03 → REQUIREMENTS-02 → RETURN-01, which then joins the path above
- RETURN-04 → UI-02 → RELEASE-01, beside TEST-01

Nothing is left: REPORT-02 was the last card.

The numbers in card IDs only show the order we created them in. They don't mean the cards have to be done in that order. This map does.