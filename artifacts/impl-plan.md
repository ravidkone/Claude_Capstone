# Implementation Plan

## Overview
Scope: build the Selenium WebDriver + Java + Cucumber BDD (Page Object Model) framework described in `artifacts/architecture.md` (revision 3, AD-001..AD-013) to verify the OrangeHRM login page against FR-001..FR-006 and NFR-002 (AC-001..AC-008).

Epics and delivery sequence:

1. **E1 Build and configuration foundation:** `pom.xml`, `config.properties`, `ConfigReader`, `ConfigReaderTest`, and the NFR-002 pre-navigation HTTPS guard (TASK-001..TASK-003, TASK-018).
2. **E2 Driver and runtime infrastructure:** `DriverManager`, `BasePage`, `Hooks`, `TestRunner` (TASK-004..TASK-007).
3. **E3 Page objects:** `LoginPage`, `DashboardPage`, `ResetPasswordPage` (TASK-008..TASK-011).
4. **E4 Scenarios and step bindings:** `login.feature` and `LoginSteps` for FR-001, FR-005, FR-006, FR-003, FR-002 (TASK-012..TASK-016).
5. **E5 NFR-002 post-submit scheme check:** TASK-024 (AC-008, AD-013).
6. **E6 FR-004 best-effort indicator check:** TASK-019, TASK-020 (AD-012).
7. **E7 Execution policy:** parallelism, retry, fail-fast (TASK-017).
8. **E8 Quality gates:** code review, verification, PR (TASK-021..TASK-023).

**Status (revision 5):** Steps 5 to 7 are complete. TASK-001..TASK-022 and TASK-024 are Done, in local commits on `master` (2e958c2 through b3ab7c5). TASK-023 (PR) is in progress: the changelog and PR description are drafted and nothing is pushed.

All design-review findings DR-001..DR-017 have been decided by the user. DR-003..DR-012, previously Proposed, are now confirmed. TASK IDs are unchanged from revisions 1..3.

## Source References
- Architecture: `artifacts/architecture.md` (revision 3, AD-001..AD-013; uncommitted, so commit is Not Found)
- Requirements: `artifacts/requirements.md` (FR-001..FR-006, NFR-002, AC-001..AC-008; last commit 86e11e0, later revisions uncommitted)
- Design review: `artifacts/design-review.md` (DR-001..DR-017; uncommitted)
- Implementation commits (local, `master`, checked with `git log` and `git show --stat`):
  - 2e958c2: `pom.xml`, `ConfigReader.java`, `ConfigReaderTest.java`, `config.properties`
  - ed3743c: `DriverManager`, `Hooks`, `BasePage`, `BasePageHttpsCheckTest`, `DashboardPage`, `LoginPage`, `ResetPasswordPage`, `TestRunner`
  - 7794ba4: `LoginSteps.java`, `login.feature`
  - ee296de: `generateDocs/implementation.md`
- Project constraints: `.claude/CLAUDE.md`

## Assumptions and Constraints

### Confirmed decisions
- DR-001: NFR-002 HTTPS-only base URL. AC-007 covers the refusal before navigation (AD-007).
- DR-002: FR-004 is a best-effort check that never fails the scenario. It is reported as partially verifiable (AC-004, AD-012).
- DR-003: new scenario tags. `@TS_LOG_008` is the FR-001 Enter-key submit, `@TS_LOG_009` the FR-002 page elements, and `@TS_LOG_010` the FR-004 best-effort indicator.
- DR-004: the placeholder attribute must be non-empty. The exact text "Username"/"Password" is a disabled secondary check.
- DR-005: logo, footer, and social links are checked for presence and visibility only.
- DR-006: the Employee role is out of scope. It is recorded as a known limitation in the verification report.
- DR-007: no automatic scenario retry, sequential execution by default, and fail fast when the base URL is unreachable.
- DR-008 / DR-016: AD-013 is accepted. URL scheme and suffix checks live in `BasePage`/`DashboardPage`, and `LoginSteps` only calls them.
- DR-009: Cucumber JSON and HTML reports under `target/cucumber-reports/`. CI is deferred.
- DR-010: keep the demo-password guard, never log credentials, and document that the demo credential is public test data.
- DR-011: tasks are ordered by FR number within each priority tier. `base.url` = `https://opensource-demo.orangehrmlive.com/web/index.php/auth/login`, provided by the user.
- DR-012: Selenium, Cucumber, and JUnit versions are pinned in `pom.xml`, and drivers come from Selenium Manager.
- DR-015: AC-008 under NFR-002 requires that, after the login submit, the page URL scheme is exactly `https`, and the scenario fails otherwise.
- DR-017: the AD-012/AD-013 citations in `architecture.md` are corrected in revision 3.
- AD-001..AD-013 stand as written. `CLAUDE.md` mandates Java 11+, Maven, Selenium, Cucumber (JUnit runner), POM, explicit waits only, no Selenium calls in step definitions, and a ThreadLocal driver.

### Assumptions
- FR and NFR business priority is Not Found. Task priorities are planning priorities from the `plan-implementation` skill rules. They do not represent business priority.

### Constraints
- The system under test is the external public demo site at the confirmed `base.url`. It is not controllable and may change or be unavailable.
- NFR-002 is the only NFR. NFR-001 is unassigned in `requirements.md` and is not used here.
- The dashboard URL prefix is Not Found. Only the `/dashboard/index` suffix is asserted.
- Credentials are never logged or written to reports.
- No FR-004 indicator locator or duration was found, either in the requirements or on the live page (see TASK-019).

## Task List

### TASK-001: Create Maven project and pinned dependencies

- **Status:** Done (commit 2e958c2)
- **Priority:** High
- **FR/NFR:** FR-001..FR-006, NFR-002 (enabling)
- **Architecture section:** Technology Choices (AD-002, AD-003, AD-004); Deployment
- **Depends on:** None
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Create `pom.xml` for Java 11+ with pinned versions of Selenium WebDriver, Cucumber (java, junit), and JUnit (DR-012). Rely on Selenium Manager and add no WebDriverManager dependency. Configure Surefire to run `TestRunner` and the `**/*Test.java` unit pattern. Create the package skeleton `src/test/java/com/orangehrm/{config,driver,hooks,pages,stepdefinitions,runner}` and `src/test/resources/features/`.
- **Expected output:** `pom.xml`; directory skeleton.
- **Validation:** `mvn clean install -DskipTests` succeeds; no unpinned (range or `LATEST`) versions in `pom.xml`.

### TASK-002: Implement ConfigReader and config.properties (precedence and credential guard)

- **Status:** Done (commit 2e958c2)
- **Priority:** High
- **FR/NFR:** FR-001, FR-005 (test data); the NFR-002 guard is in TASK-018
- **Architecture section:** Key Components (`ConfigReader`, `config.properties`); AD-007 (precedence part); AD-009; Security Considerations
- **Depends on:** TASK-001
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Singleton `ConfigReader` that resolves every key in this order: `-D` system property, then the environment variable (key upper-cased, `.` replaced by `_`), then `config.properties`. Provide typed getters for `base.url`, `browser`, `headless`, `explicit.wait`, `page.load.timeout`, `valid.username`, `valid.password`, `allow.insecure.base.url`. `getValidPassword()` refuses the committed demo password unless `base.url` targets the public demo host (AD-009, DR-010). In `config.properties`, set `base.url=https://opensource-demo.orangehrmlive.com/web/index.php/auth/login` and do not set `allow.insecure.base.url`. Credential values are never logged. Document in a comment that the demo credential is public test data (DR-010).
- **Expected output:** `src/test/java/com/orangehrm/config/ConfigReader.java`; `src/test/resources/config.properties`.
- **Validation:** TASK-003 unit tests pass. `config.properties` contains the confirmed `base.url`. A code read confirms no credential value is logged.

### TASK-003: Unit-test ConfigReader precedence and credential guard

- **Status:** Done (commit 2e958c2)
- **Priority:** High
- **FR/NFR:** FR-001 (test data integrity)
- **Architecture section:** Key Components (`ConfigReaderTest`); AD-007 (precedence); AD-009
- **Depends on:** TASK-002
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** `ConfigReaderTest` covers the `-D` > env > file precedence, the env-key name mapping, and the demo-password guard. The guard is accepted for the confirmed demo host (`opensource-demo.orangehrmlive.com`) and refused for any other host. The NFR-002 cases are in TASK-018.
- **Expected output:** `src/test/java/com/orangehrm/config/ConfigReaderTest.java`.
- **Validation:** `mvn test -Dtest=ConfigReaderTest` passes deterministically with no network access.

### TASK-018: Implement the NFR-002 pre-navigation HTTPS guard (AC-007)

- **Status:** Done (commit 2e958c2)
- **Priority:** High
- **FR/NFR:** NFR-002 (AC-007)
- **Architecture section:** AD-007; Key Components (`ConfigReader`, `ConfigReaderTest`); Security Considerations (Transport)
- **Depends on:** TASK-002, TASK-003
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Make `ConfigReader.getBaseUrl()` fail closed with a descriptive error when the scheme is not `https`, unless `allow.insecure.base.url=true`. The error is raised before any browser session navigates (AC-007). Add `ConfigReaderTest` cases for the three pre-navigation measurable targets of NFR-002. Code and test comments cite `NFR-002 / AC-007`. The post-submit check is TASK-024. This task must be complete before the first browser scenario runs (TASK-012).
- **Expected output:** Updates to `ConfigReader.java` and `ConfigReaderTest.java`.
- **Validation:** Unit tests show that `http` without the override raises an error and makes zero navigations, `https` (including the confirmed `base.url`) is accepted, and `http` with `allow.insecure.base.url=true` is accepted.

### TASK-004: Implement DriverManager (ThreadLocal WebDriver)

- **Status:** Done (commit ed3743c)
- **Priority:** High
- **FR/NFR:** FR-001..FR-006 (enabling)
- **Architecture section:** Key Components (`DriverManager`); AD-004; AD-006
- **Depends on:** TASK-002
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** `ThreadLocal<WebDriver>` create, get, and quit for chrome, firefox, and edge, selected by `browser`, with a `headless` option and `page.load.timeout`. No implicit wait is set (AD-005). Drivers are resolved through Selenium Manager (DR-012). An unsupported browser value fails with a clear message.
- **Expected output:** `src/test/java/com/orangehrm/driver/DriverManager.java`.
- **Validation:** Code review confirms no `implicitlyWait` call and that `ThreadLocal.remove()` runs on quit. A smoke run in TASK-012 opens and quits the configured browser.

### TASK-005: Implement BasePage explicit-wait and URL helpers

- **Status:** Done (commit ed3743c)
- **Priority:** High
- **FR/NFR:** FR-001, FR-004, FR-005, FR-006; NFR-002 (AC-008, via TASK-024)
- **Architecture section:** Key Components (`BasePage`); AD-005; AD-013
- **Depends on:** TASK-004
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Shared helpers built on `WebDriverWait` with `explicit.wait`:
  - wait for visible, clickable, and text present;
  - a "not displayed" check that does not pay a long wait;
  - the AD-013 URL helpers `currentUrl()` and `urlEndsWith(String)`.

  `isOnHttps()` belongs to TASK-024.
- **Expected output:** `src/test/java/com/orangehrm/pages/BasePage.java`.
- **Validation:** Used by TASK-008..TASK-011, TASK-019 and TASK-024. Code review confirms explicit waits only.

### TASK-006: Implement Cucumber Hooks (lifecycle and failure screenshot)

- **Status:** Done (commit ed3743c)
- **Priority:** High
- **FR/NFR:** FR-001..FR-006 (enabling)
- **Architecture section:** Key Components (`Hooks`); AD-006; AD-008; Reliability and Observability; DR-010
- **Depends on:** TASK-004
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** `@Before` creates the driver. `@After` attaches a PNG screenshot to the scenario on failure, then always quits the driver, including after an exception during capture. No credential values are written to the scenario log.
- **Expected output:** `src/test/java/com/orangehrm/hooks/Hooks.java`.
- **Validation:** A deliberately failing scenario shows an attached screenshot in the report and leaves no browser process running.

### TASK-007: Implement TestRunner and report output

- **Status:** Done (commit ed3743c)
- **Priority:** High
- **FR/NFR:** FR-001..FR-006 (enabling)
- **Architecture section:** Key Components (`TestRunner`); AD-003; Reliability and Observability; DR-009
- **Depends on:** TASK-001
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** JUnit `@RunWith(Cucumber.class)` runner with features at `src/test/resources/features`, glue `com.orangehrm.stepdefinitions` and `com.orangehrm.hooks`, and plugins `pretty`, `json:target/cucumber-reports/cucumber.json`, `html:target/cucumber-reports/cucumber.html` (DR-009). Tag filtering is supported through `-Dcucumber.filter.tags`.
- **Expected output:** `src/test/java/com/orangehrm/runner/TestRunner.java`.
- **Validation:** `mvn test` produces the JSON and HTML report files under `target/cucumber-reports/`.

### TASK-008: Implement LoginPage core interactions (credentials, submit, messages)

- **Status:** Done (commit ed3743c)
- **Priority:** High
- **FR/NFR:** FR-001, FR-005, FR-006
- **Architecture section:** Key Components (`LoginPage`); AD-001; AD-005
- **Depends on:** TASK-005
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Locators and actions: open the login page from `ConfigReader.getBaseUrl()`, enter username, enter password, click Login, submit with Enter, read the "Invalid credentials" error text, read the per-field "Required" messages for Username and Password, and check that the page is still the login page. Locators live only in this class.
- **Expected output:** `src/test/java/com/orangehrm/pages/LoginPage.java` (core methods).
- **Validation:** Exercised by TASK-012..TASK-014.

### TASK-009: Implement DashboardPage URL verification

- **Status:** Done (commit ed3743c)
- **Priority:** High
- **FR/NFR:** FR-001
- **Architecture section:** Key Components (`DashboardPage`); AD-013
- **Depends on:** TASK-005
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Wait for and confirm that the current URL ends in `/dashboard/index`, using `BasePage.urlEndsWith` (AD-013). The URL prefix is not asserted, because it is Not Found.
- **Expected output:** `src/test/java/com/orangehrm/pages/DashboardPage.java`.
- **Validation:** Exercised by TASK-012.

### TASK-010: Extend LoginPage with page-element and masking checks

- **Status:** Done (commit ed3743c)
- **Priority:** Medium
- **FR/NFR:** FR-002, FR-003
- **Architecture section:** Key Components (`LoginPage`); AD-010; DR-004; DR-005
- **Depends on:** TASK-008
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Add presence and visibility checks for:
  - the logo/branding element;
  - the Username and Password inputs, with non-empty placeholders (DR-004; the exact-text check stays disabled);
  - the Login button;
  - the "Forgot your password?" link;
  - a non-empty footer copyright text;
  - at least one social link (DR-005).

  Do not check link targets, assets, or exact content. Return the Password input's `type` attribute for the FR-003 masking check (AD-010).
- **Expected output:** Added methods in `LoginPage.java`.
- **Validation:** Exercised by TASK-015 and TASK-016.

### TASK-011: Implement minimal ResetPasswordPage

- **Status:** Done (commit ed3743c)
- **Priority:** Low
- **FR/NFR:** FR-002 (link presence only)
- **Architecture section:** Key Components (`ResetPasswordPage`); AD-011; DR-014
- **Depends on:** TASK-005
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Minimal page object that extends `BasePage`, with no navigation flow and no tests of reset behavior (out of scope).
- **Expected output:** `src/test/java/com/orangehrm/pages/ResetPasswordPage.java`.
- **Validation:** It compiles, and no scenario exercises the reset flow.

### TASK-012: Scenarios and steps for valid login (TS_LOG_001, TS_LOG_008)

- **Status:** Done (commit 7794ba4)
- **Priority:** High
- **FR/NFR:** FR-001 (AC-001)
- **Architecture section:** Recommended Architecture (Specification and Binding layers); Data Flow; AD-003; DR-003
- **Depends on:** TASK-006, TASK-007, TASK-008, TASK-009, TASK-018
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Create `login.feature` with `@TS_LOG_001 @positive` (Login click) and `@TS_LOG_008 @positive` (Enter key, DR-003), each with a `# FR-001 / AC-001` comment. Create `LoginSteps` with Given/When/Then bindings that use `valid.username`/`valid.password` from `ConfigReader` and assert through `DashboardPage`. Steps contain no Selenium calls. TASK-024 adds the AC-008 post-submit assertion.
- **Expected output:** `src/test/resources/features/login.feature`; `src/test/java/com/orangehrm/stepdefinitions/LoginSteps.java`.
- **Validation:** `mvn test -Dcucumber.filter.tags="@TS_LOG_001 or @TS_LOG_008"` passes against the confirmed `base.url`.

### TASK-024: Implement the NFR-002 post-submit HTTPS scheme check (AC-008)

- **Status:** Done (commits ed3743c for the page-layer check and `BasePageHttpsCheckTest`; 7794ba4 for the AC-008 step wiring)
- **Priority:** High
- **FR/NFR:** NFR-002 (AC-008)
- **Architecture section:** AD-007; AD-013; Security Considerations (Transport)
- **Depends on:** TASK-005, TASK-012, TASK-018
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Add `isOnHttps()` to the page layer (`BasePage`, used by `DashboardPage`/`LoginPage`, AD-013). It returns whether the current page URL scheme is exactly `https`, which is checked once the page after the login submit has finished loading. In `LoginSteps`, add a post-submit step that fails the scenario when the scheme is not `https` and `allow.insecure.base.url` is not `true` (AC-008). The step contains only the call and the assertion. Wire it into the post-submit flow of TS_LOG_001 and TS_LOG_008, and into the invalid and blank submits of TASK-013/TASK-014, where the login page itself is the page after submit. Comments cite `NFR-002 / AC-008`.
- **Expected output:** Updates to `BasePage.java` (and `DashboardPage.java` if it delegates), `LoginSteps.java`, `login.feature`; unit test `BasePageHttpsCheckTest.java`.
- **Validation:** TS_LOG_001 and TS_LOG_008 pass against the confirmed `https` `base.url`. `BasePageHttpsCheckTest` shows the check rejects a non-`https` URL value and that the override skips the assertion. No Selenium calls are added to `LoginSteps`.

### TASK-013: Scenarios for invalid credentials (TS_LOG_002, TS_LOG_003)

- **Status:** Done (commit 7794ba4)
- **Priority:** Medium
- **FR/NFR:** FR-005 (AC-005)
- **Architecture section:** Data Flow (invalid branch); AD-009
- **Depends on:** TASK-012
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Add `@TS_LOG_002 @negative` (Admin / wrongpass) and `@TS_LOG_003 @negative` (InvalidUser / admin123), as a Scenario Outline or separate scenarios. They assert that the browser stays on the login page and that "Invalid credentials" is displayed. The invalid values are feature-file test data (AD-009).
- **Expected output:** Updated `login.feature` and `LoginSteps.java`.
- **Validation:** `mvn test -Dcucumber.filter.tags="@TS_LOG_002 or @TS_LOG_003"` passes.

### TASK-014: Scenarios for required-field validation (TS_LOG_004..TS_LOG_006)

- **Status:** Done (commit 7794ba4)
- **Priority:** Medium
- **FR/NFR:** FR-006 (AC-006)
- **Architecture section:** Data Flow (blank-field branch)
- **Depends on:** TASK-012
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Add `@TS_LOG_004`, `@TS_LOG_005`, `@TS_LOG_006 @validation`. They assert that "Required" appears under each blank field and is absent under a filled field, using the non-paying "not displayed" helper (AD-005).
- **Expected output:** Updated `login.feature` and `LoginSteps.java`.
- **Validation:** `mvn test -Dcucumber.filter.tags="@validation"` passes.

### TASK-015: Scenario for password masking (TS_LOG_007)

- **Status:** Done (commit 7794ba4)
- **Priority:** Medium
- **FR/NFR:** FR-003 (AC-003)
- **Architecture section:** AD-010
- **Depends on:** TASK-010, TASK-012
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Add `@TS_LOG_007` (tagged `@validation`, since the story labels it Security/UI). It types a value into the Password field and asserts that the input `type` is `password`.
- **Expected output:** Updated `login.feature` and `LoginSteps.java`.
- **Validation:** `mvn test -Dcucumber.filter.tags="@TS_LOG_007"` passes.

### TASK-016: Scenario for login page core elements (TS_LOG_009)

- **Status:** Done (commit 7794ba4)
- **Priority:** Medium
- **FR/NFR:** FR-002 (AC-002)
- **Architecture section:** Architectural Goals and Drivers (FR-002); DR-003, DR-004, DR-005
- **Depends on:** TASK-010, TASK-012
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Add `@TS_LOG_009 @validation` (DR-003). It asserts the presence and visibility of every FR-002 element and non-empty placeholders. No link-target or exact-content checks.
- **Expected output:** Updated `login.feature` and `LoginSteps.java`.
- **Validation:** `mvn test -Dcucumber.filter.tags="@TS_LOG_009"` passes.

### TASK-017: Apply execution policy (no retry, sequential, fail fast)

- **Status:** Done (commits 2e958c2 for the Surefire configuration in `pom.xml`; ed3743c for the fail-fast handling in `LoginPage`)
- **Priority:** Medium
- **FR/NFR:** FR-001..FR-006 (reliability of execution)
- **Architecture section:** Reliability and Observability; Scalability and Performance; AD-006; DR-007
- **Depends on:** TASK-006, TASK-007
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Keep the Surefire and Cucumber default sequential (no forks, no parallel), and add no rerun or retry plugin. In `Hooks` or `LoginPage.open`, fail fast with a clear message when the base URL cannot be loaded within `page.load.timeout` (DR-007).
- **Expected output:** `pom.xml` Surefire configuration; fail-fast handling in `LoginPage.java`.
- **Validation:** Running with an unreachable `https` `-Dbase.url` fails quickly with a descriptive message. There is no retry entry in the report.

### TASK-019: Implement the FR-004 best-effort loading-indicator observation in LoginPage

- **Status:** Done (commit ed3743c)
- **Priority:** Medium
- **FR/NFR:** FR-004 (AC-004, partially verifiable)
- **Architecture section:** Architectural Goals and Drivers (FR-004); AD-005; AD-012
- **Depends on:** TASK-008
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Add a `LoginPage` method, used right after submit, that observes the authentication indicator and returns `observed`, `not observed`, or `not observed (locator Not Found)`. It never throws an assertion error (AD-012).
  - **Locator:** taken only from the live DOM. It is never guessed, and its source is recorded in a code comment.
  - **Duration:** no new timing value is introduced. The observation polls from submit until the authentication outcome appears, up to the existing `explicit.wait`.
- **Implementation finding:** on 2026-12-18 the implementer inspected the live DOM at the confirmed `base.url` and found no authentication spinner on the login page during the request. The only loader seen is a dashboard widget loader (`.oxd-loading-spinner`, class `orangehrm-dashboard-widget-loader`), which belongs to the Dashboard after the redirect and is not used as the FR-004 indicator. The check therefore returns `not observed (locator Not Found)`, and this reasoning is recorded in the comment on `LoginPage.java`. FR-004 is reported as partially verifiable on that basis (TASK-022).
- **Expected output:** Added method in `LoginPage.java`.
- **Validation:** Code review confirms the method cannot fail a scenario and that the locator finding is recorded. A run completes green with `not observed (locator Not Found)` recorded.

### TASK-020: Scenario for the FR-004 loading indicator (TS_LOG_010)

- **Status:** Done (commit 7794ba4)
- **Priority:** Medium
- **FR/NFR:** FR-004 (AC-004, partially verifiable)
- **Architecture section:** Data Flow ("loading indicator observed or not observed"); AD-012; DR-003
- **Depends on:** TASK-012, TASK-019
- **Blocked by:** None
- **Target agent:** Implementation Agent
- **Description:** Add `@TS_LOG_010 @positive` with a `# FR-004 / AC-004 (best-effort, AD-012)` comment. The scenario submits valid credentials, calls the TASK-019 observation, and writes the outcome to the scenario log (`scenario.log`). It does not assert on the outcome. The scenario's pass or fail result comes from the FR-001 outcome and the AC-008 check only.
- **Expected output:** Updated `login.feature` and `LoginSteps.java`.
- **Validation:** `mvn test -Dcucumber.filter.tags="@TS_LOG_010"` passes whatever the indicator outcome, and the outcome text appears in the Cucumber JSON/HTML report.

### TASK-021: Code review of the framework

- **Status:** Done (review commits 4cd28ff, 0578a41, f9bb437, 6033c80, ad1a0a4, f057a3c, 7090d70)
- **Priority:** High
- **FR/NFR:** FR-001..FR-006; NFR-002 (AC-007, AC-008)
- **Architecture section:** AD-001, AD-005, AD-006, AD-007, AD-012, AD-013; Security Considerations
- **Depends on:** TASK-001..TASK-020, TASK-024
- **Blocked by:** None
- **Target agent:** Review Agent
- **Description:** Review against `code-quality.md` and `tests.md`. Check:
  - no Selenium calls in step definitions, and the URL and scheme checks live only in the page layer (AD-013);
  - no implicit wait, and `ThreadLocal` cleanup on quit;
  - credentials are never logged or written to reports, and screenshots are taken only while the password is masked (DR-010);
  - pinned dependency versions;
  - the NFR-002 guard fails closed (AC-007), and the post-submit check fails the scenario (AC-008);
  - the FR-004 check cannot fail a scenario, and its locator finding is recorded (AD-012);
  - FR/NFR/TS_LOG traceability comments are present and current;
  - leftover "(Proposed)" annotations in code comments (for example `pom.xml` and `LoginPage.java` on DR-007) are updated now that the findings are confirmed.
- **Expected output:** Review findings and fixes.
- **Validation:** No open Critical or High review findings.

### TASK-022: Verify implementation and write verification report

- **Status:** Done (commits e4a4c4b, b3ab7c5)
- **Priority:** High
- **FR/NFR:** FR-001..FR-006; NFR-002 (AC-007, AC-008)
- **Architecture section:** Deployment; Reliability and Observability; AD-012; DR-006, DR-009
- **Depends on:** TASK-021
- **Blocked by:** None
- **Target agent:** Verify Agent
- **Description:** Run `mvn test` against the confirmed `base.url` and read `target/cucumber-reports/`. Build an FR/NFR/AC to TASK to scenario coverage matrix. Report each item as follows:
  - FR-004: partially verifiable, with the TS_LOG_010 outcome `not observed (locator Not Found)` (TASK-019 finding, AD-012).
  - NFR-002 AC-007: from the `ConfigReaderTest` results.
  - NFR-002 AC-008: from the post-submit assertion in TS_LOG_001, TS_LOG_008 and the other submit scenarios, plus `BasePageHttpsCheckTest`.
  - Employee role: a known limitation (DR-006).
- **Expected output:** `artifacts/verification-report.md`.
- **Validation:** Every FR-001..FR-006 and NFR-002 (AC-007, AC-008) row has a result or an explicit Not Found status, with no orphans.

### TASK-023: Create pull request and changelog

- **Status:** In progress (draft changelog and PR description written; not pushed)
- **Priority:** Medium
- **FR/NFR:** FR-001..FR-006; NFR-002
- **Architecture section:** SDLC Pipeline Components
- **Depends on:** TASK-022
- **Blocked by:** None
- **Target agent:** PR Agent
- **Description:** Open the PR with Changes Made and Reviewer Checklist citing FR/NFR/AC and TASK IDs and commits 2e958c2, ed3743c and 7794ba4, and update `artifacts/CHANGELOG.md`. State that FR-004 is partially verifiable (TASK-019 finding).
- **Expected output:** Pull request; `artifacts/CHANGELOG.md`.
- **Validation:** The PR body traceability matrix matches `verification-report.md`.

## Parallelization Opportunities
All tasks except TASK-023 are complete. TASK-023 is the last task, so there is nothing left to run in parallel.

## Blocked Tasks
| Task | Blocked by | Unblock criteria |
| --- | --- | --- |
| None | All design decisions (DR-001..DR-017) are resolved and `base.url` is confirmed. | N/A |

## Risks and Open Questions
- **FR-004 not observable:** the live login page shows no authentication spinner (TASK-019 finding), so FR-004 is reported as partially verifiable. An indicator regression, or a future indicator, will not fail the suite (accepted trade-off, AD-012). If OrangeHRM later adds an indicator, its locator needs to be captured from the live DOM.
- **Uncommitted SDLC artifacts:** `architecture.md`, `design-review.md` and `impl-plan.md` are uncommitted, and `requirements.md` has uncommitted changes since 86e11e0. The PR (TASK-023) should account for them.
- **Stale annotations in code:** some code comments still say "(Proposed)" for findings that are now confirmed (for example DR-007 in `pom.xml` and `LoginPage.java`). This is listed as a check in TASK-021.
- **FR/NFR priority Not Found:** task priorities are planning priorities only.
- **External SUT:** demo-site UI, credential, or availability changes at the confirmed `base.url` can fail scenarios with no code defect.
- **Shared Admin account:** demo-site rate limits are Not Found. Execution is sequential (DR-007).

## Recommended First Task for Implementation Agent
Implementation, review and verification are complete. Next task: TASK-023 — create the PR (PR Agent), pending the user's push approval.
