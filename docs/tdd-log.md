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

## SETUP-05 POST /sign-in answers 503 and logs a warning when the database is down

- Who: Beytullah Arslan. Test and code drafted by AI (Claude), checked by Beytullah; Beytullah made each commit and push.
- Requirement / card: SETUP-05 (#35), "errors are logged with enough detail to diagnose them, without passwords or personal data". Gökhan Koray's review of PR #52 found that a database error during `/sign-in` closed the connection with no answer and logged nothing. `/products` and `/orders` already answer 503 and log a warning.
- Test: `SignInHandlerTest.databaseDownGets503AndIsLogged`. The account lookup throws as the database would, and the test checks the 503, one warning, and that the warning has neither the email nor the password in it.
- Red: [f7b43bd](https://github.com/GKB-Ninja/TechOne/commit/f7b43bd0030ea064fdbad7b1b41d0957804c705e), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/50147043362)
  ```
  [ERROR]   SignInHandlerTest.databaseDownGets503AndIsLogged:129 expected: <503> but was: <501>
  [ERROR] Tests run: 32, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 31 tests passed. The Red commit made a database error answer 501, so the test failed on its status code instead of on a closed connection.
- Green: [a4e49d6](https://github.com/GKB-Ninja/TechOne/commit/a4e49d6daa7b11694d79ff4c0c1c7849bd7f3df1), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/50149071636)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.SignInHandlerTest
  [INFO] Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change is a log line and a status code in the catch the Red added, the same shape as `CatalogHandler` and `OrderHandler`.

## USER-01 POST /sign-in answers with a token and the role

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "a user signs in, and the app knows whether they are a customer or staff"
- Test: `SignInHandlerTest.staffSignsInAndGetsATokenAndRole`, `SignInHandlerTest.wrongPasswordGets401`, `SignInHandlerTest.notJsonGets400`
- Red: [751c463](https://github.com/GKB-Ninja/TechOne/commit/751c463f831df34cc80431b39d3bc523bf3d8724), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49309894010)
  ```
  [ERROR]   SignInHandlerTest.notJsonGets400:85 expected: <400> but was: <501>
  [ERROR]   SignInHandlerTest.staffSignsInAndGetsATokenAndRole:65 expected: <200> but was: <501>
  [ERROR]   SignInHandlerTest.wrongPasswordGets401:77 expected: <401> but was: <501>
  [ERROR] Tests run: 31, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 28 tests passed. The `SignInHandler` skeleton answered every request with 501, so each test failed on its status code. The Red commit also added Gson to `pom.xml` (architecture note D6), so the test could read the JSON answer.
- Green: [5e7b6bf](https://github.com/GKB-Ninja/TechOne/commit/5e7b6bf9ece343d0f965de4e5ffd0a86048e51ce), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49310882051)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.SignInHandlerTest
  [INFO] Tests run: 31, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [411d976](https://github.com/GKB-Ninja/TechOne/commit/411d976f5d1f5f5d73f034039cb83476c5d89cd2), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49311778374), 31 tests green. The error answers of `SignInHandler` and `StaffOnly` now come from one `JsonResponse.error`, which writes `{"error": ...}` with Gson.

## USER-01 staff-only actions refuse anonymous users and customers, and nothing runs

- Who: Kerem Özakça. Test drafted by AI (Claude) at Kerem's request and checked by Kerem; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "staff-only actions are refused for customers and anonymous users, and nothing changes". Tested with a stand-in action, so INVENTORY-01 and RETURN-03 can wrap their real actions in the same `StaffOnly` (team decision on #17, 2026-12-14).
- Test: `StaffOnlyTest.anonymousUserGets401AndNothingRuns`, `StaffOnlyTest.unknownTokenGets401AndNothingRuns`, `StaffOnlyTest.customerGets403AndNothingRuns`, `StaffOnlyTest.staffRunsTheAction`
- Red: [d837bb0](https://github.com/GKB-Ninja/TechOne/commit/d837bb0eb7d82a4bbffd7b5b607b32ca4ed489b1), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49305839879)
  ```
  [ERROR]   StaffOnlyTest.anonymousUserGets401AndNothingRuns:66 expected: <401> but was: <204>
  [ERROR]   StaffOnlyTest.customerGets403AndNothingRuns:82 expected: <403> but was: <204>
  [ERROR]   StaffOnlyTest.unknownTokenGets401AndNothingRuns:73 expected: <401> but was: <204>
  [ERROR] Tests run: 28, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 25 tests passed. The `StaffOnly` skeleton ran the action for everyone, so the stand-in action answered 204 where 401 or 403 was expected. `staffRunsTheAction` already passed, because the skeleton never refused anyone.
- Green: [1f554f9](https://github.com/GKB-Ninja/TechOne/commit/1f554f91337bc1fb629eb34862ceba26fcf59e62), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49306737554)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.StaffOnlyTest
  [INFO] Tests run: 28, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [12936cc](https://github.com/GKB-Ninja/TechOne/commit/12936cca6f38d97260247a6720262a7d85e62dbb), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49307960882), 28 tests green. `CatalogHandler` and `StaffOnly` wrote JSON answers the same way, so both now use one `JsonResponse.send`.

## USER-01 a session token says who is signed in

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "the app knows whether they are a customer or staff" on the requests after sign-in
- Test: `SessionsTest.tokenFindsItsUser`, `SessionsTest.unknownTokenFindsNobody`, `SessionsTest.eachSessionGetsItsOwnToken`
- Red: [e848c2d](https://github.com/GKB-Ninja/TechOne/commit/e848c2da42485e1d22e36529db3ad9fc2e1b0e38), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49301876983)
  ```
  [ERROR]   SessionsTest.eachSessionGetsItsOwnToken:39 expected: not equal but was: <>
  [ERROR]   SessionsTest.tokenFindsItsUser:24 expected: <Optional[User[id=1, email=customer@techone.test, role=CUSTOMER]]> but was: <Optional.empty>
  [ERROR] Tests run: 24, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 22 tests passed. The `Sessions` skeleton returned an empty token and found nobody, so both tests failed on their assertions. `unknownTokenFindsNobody` already passed, because the skeleton found nobody for any token.
- Green: [3bcde71](https://github.com/GKB-Ninja/TechOne/commit/3bcde71b0368567337eca91173874111ddfd601d), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49303355446)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.SessionsTest
  [INFO] Tests run: 24, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because `start` makes a random token and stores it in five lines and `find` is one lookup, with no duplication to remove.

## USER-01 sign-in returns the user with their role

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "a user signs in, and the app knows whether they are a customer or staff"
- Test: `SignInServiceTest.customerSignsIn`, `SignInServiceTest.staffSignsIn`, `SignInServiceTest.wrongPasswordDoesNotSignIn`, `SignInServiceTest.unknownEmailDoesNotSignIn`
- Red: [1f2ee9f](https://github.com/GKB-Ninja/TechOne/commit/1f2ee9fabe3aaf740dc1df7203da960b3851fcc8), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49177955441)
  ```
  [ERROR]   SignInServiceTest.customerSignsIn:30 expected: <Optional[User[id=1, email=customer@techone.test, role=CUSTOMER]]> but was: <Optional.empty>
  [ERROR]   SignInServiceTest.staffSignsIn:37 expected: <Optional[User[id=2, email=staff@techone.test, role=STAFF]]> but was: <Optional.empty>
  [ERROR] Tests run: 21, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 19 tests passed. The `SignInService` skeleton signed nobody in, so both tests failed on their assertions. The two "does not sign in" tests already passed, because the skeleton refused everyone.
- Green: [c86bd3b](https://github.com/GKB-Ninja/TechOne/commit/c86bd3b9b7564265f11a2d7589b36a4f98c763de), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49178964035)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.SignInServiceTest
  [INFO] Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [a48030a](https://github.com/GKB-Ninja/TechOne/commit/a48030a78d3941e8ac9642fe78ea73d1b53b7fad), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49179469693), 21 tests green. Only indentation and blank lines were tidied: `signIn` is one find, one password check and one mapping, so no structural change was useful.

## USER-01 passwords are stored as salted hashes

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "no ... plain-text passwords are in the repo"
- Test: `PasswordHasherTest.hashDoesNotContainThePassword`, `PasswordHasherTest.rightPasswordMatches`, `PasswordHasherTest.wrongPasswordDoesNotMatch`, `PasswordHasherTest.samePasswordGivesDifferentHashes`
- Red: [d39aa28](https://github.com/GKB-Ninja/TechOne/commit/d39aa28bd7228d7cbe6646c159291bcadb112020), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49174966218)
  ```
  [ERROR]   PasswordHasherTest.hashDoesNotContainThePassword:22 expected: <false> but was: <true>
  [ERROR]   PasswordHasherTest.rightPasswordMatches:30 expected: <true> but was: <false>
  [ERROR]   PasswordHasherTest.samePasswordGivesDifferentHashes:47 expected: not equal but was: <correct horse>
  [ERROR] Tests run: 17, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 14 tests passed. The `PasswordHasher` skeleton returned the password itself as the "hash" and matched nothing, so the three tests failed on their assertions. `wrongPasswordDoesNotMatch` already passed, because the skeleton matched nothing.
- Green: [7d2313c](https://github.com/GKB-Ninja/TechOne/commit/7d2313c2bfef7ad7c1cecf2cde4488af46dc86ae), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49176075217)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.PasswordHasherTest
  [INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [3b51fe7](https://github.com/GKB-Ninja/TechOne/commit/3b51fe7d92067aea3018454fa3f707af952c29b2), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49176838112), 17 tests green. Writing and reading the stored text `pbkdf2-sha256$<iterations>$<salt>$<hash>` were spread over `hash` and `matches`; one private `StoredHash` record now owns that format.

## USER-01 only signed-in staff pass the staff-only check

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance (the first test was shown as an example); code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "staff-only actions are refused for customers and anonymous users"
- Test: `AccessTest.anonymousUserIsRefused`, `AccessTest.customerIsRefused`, `AccessTest.staffIsAllowed`
- Red: [719d7a2](https://github.com/GKB-Ninja/TechOne/commit/719d7a2483395c6eb0e3157eb4294b51b7e33028), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49172533944)
  ```
  [ERROR]   AccessTest.anonymousUserIsRefused:19 Expected com.techone.user.AccessDeniedException to be thrown, but nothing was thrown.
  [ERROR]   AccessTest.customerIsRefused:30 Expected com.techone.user.AccessDeniedException to be thrown, but nothing was thrown.
  [ERROR] Tests run: 13, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 11 tests passed. `Access.requireStaff` was still empty, so it let everyone through and both tests failed on their assertions. `staffIsAllowed` already passed, because the empty method refused nobody.
- Green: [0d41b45](https://github.com/GKB-Ninja/TechOne/commit/0d41b4535da4137c433ac0f50068524258874fc4), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49173332107)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.AccessTest
  [INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because `requireStaff` is two guard clauses, one per reason, with no duplication to remove.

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
