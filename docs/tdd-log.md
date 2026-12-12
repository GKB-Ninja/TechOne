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

## CATALOG-01 /products includes the product id

- Who: Beytullah Arslan
- Requirement / card: CATALOG-01 (#6), review of PR #41: ORDER-01 and the customer pages need the id to say which product is ordered
- Test: `CatalogHandlerTest.returnsCatalogueAsJson`
- Red: [3f64504](https://github.com/GKB-Ninja/TechOne/commit/3f6450452c14736cd65e4606a0d3a9e9356ceca6), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016270364)
  ```
  [ERROR]   CatalogHandlerTest.returnsCatalogueAsJson:46 expected: <[{"id":1,"name":"USB-C cable","category":"Accessories","price":9.90,"availableStock":12,"outOfStock":false},{"id":2,"name":"Wireless\"Pro\" mouse","category":"Accessories","price":24.50,"availableStock":0,"outOfStock":true}]> but was: <[{"name":"USB-C cable","category":"Accessories","price":9.90,"availableStock":12,"outOfStock":false},{"name":"Wireless \"Pro\" mouse","category":"Accessories","price":24.50,"availableStock":0,"outOfStock":true}]>
  [ERROR] Tests run: 10, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other nine tests passed. The expected JSON starts with `{"id":1`, but the handler still wrote `{"name"` first, so the test failed on its assertion.

  The Red edit also dropped a space from the expected JSON by mistake (`Wireless\"Pro\"`), found when the Green code still failed locally. [4596144](https://github.com/GKB-Ninja/TechOne/commit/45961444cd53d04b19a57586de9184f95c67d52a) put the space back before the Green commit; CI on it still failed only on the missing id ([CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016786022)):
  ```
  [ERROR]   CatalogHandlerTest.returnsCatalogueAsJson:46 expected: <[{"id":1,"name":"USB-C cable","category":"Accessories","price":9.90,"availableStock":12,"outOfStock":false},{"id":2,"name":"Wireless \"Pro\" mouse","category":"Accessories","price":24.50,"availableStock":0,"outOfStock":true}]> but was: <[{"name":"USB-C cable","category":"Accessories","price":9.90,"availableStock":12,"outOfStock":false},{"name":"Wireless \"Pro\" mouse","category":"Accessories","price":24.50,"availableStock":0,"outOfStock":true}]>
  [ERROR] Tests run: 10, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
- Green: [809e686](https://github.com/GKB-Ninja/TechOne/commit/809e6866f5b792088cd73725df8bac88501774bc), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016892671)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.catalog.CatalogHandlerTest
  [INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change only adds one field to `CatalogItem` and passes it through the service and the JSON, with no duplication to remove.

## CATALOG-01 catalogue lists products and marks no stock as out of stock

- Who: Beytullah Arslan
- Requirement / card: CATALOG-01 (#6)
- Test: `CatalogServiceTest.productWithNoStockIsOutOfStock` and `CatalogServiceTest.showsNameCategoryPriceAndStock`
- Red: [72e0919](https://github.com/GKB-Ninja/TechOne/commit/72e091961accf11d5efa6e4aa0872cf17fde6c7a)
  ```
  [ERROR] CatalogServiceTest.productWithNoStockIsOutOfStock:45 expected: <3> but was: <0>
  [ERROR] CatalogServiceTest.showsNameCategoryPriceAndStock:32 expected: <3> but was: <0>
  [ERROR] Tests run: 6, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other four tests passed. `CatalogService.catalogue()` still returned an empty list, so both tests failed on their assertions, not on the build or the environment.
- Green: [0d644ad](https://github.com/GKB-Ninja/TechOne/commit/0d644ad1af8fd259a179ea8e13e4a732635f791e)
  ```
  [INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.catalog.CatalogServiceTest
  [INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change is one short mapping from `Product` to `CatalogItem` with a single rule (stock 0 means out of stock), and there is no duplication to remove yet.
