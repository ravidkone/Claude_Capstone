## Summary
This PR adds a Selenium + Cucumber + JUnit login test framework (Page Object Model) for the OrangeHRM login module, targeting the public demo site. It covers FR-001 to FR-006 and NFR-002 (AC-001 to AC-008) through ten Cucumber scenarios (TS_LOG_001 to TS_LOG_010) and 24 offline unit tests. It also adds an HTTPS-only base URL guard so that test traffic is not sent over plain HTTP by accident.

Pipeline context: Steps 1 to 7 are complete. Step 7 (Verify) was approved with open items, and FR-004 is partially verifiable by user decision.

## Changes Made
Source and test code (all under the repository root):
- `pom.xml` — Maven build with pinned Selenium 4.27.0, Cucumber 7.20.1, JUnit 4.13.2 and Surefire 3.2.5; `maven.compiler.release` 11 (TASK-001, DR-012).
- `src/test/resources/config.properties` — `base.url` set to the demo login URL; `allow.insecure.base.url` deliberately absent; `page.load.timeout` 60 (TASK-002, RV-002). Contains the public demo credential, which is test data (DR-010).
- `src/test/java/com/orangehrm/config/ConfigReader.java` — precedence `-D` > environment > properties; `getBaseUrl()` fails closed unless `https` or the explicit override is set; demo-password guard (TASK-002, TASK-018, AC-007, AD-007, AD-009). Note: `get` trims values (see Known Limitations).
- `src/test/java/com/orangehrm/config/ConfigReaderTest.java` — 14 unit tests for precedence, the HTTPS guard and the demo-password guard (TASK-003, AC-007).
- `src/test/java/com/orangehrm/driver/DriverManager.java` — ThreadLocal WebDriver lifecycle for chrome, firefox and edge; no implicit wait; `remove()` on quit (TASK-004, AD-002).
- `src/test/java/com/orangehrm/pages/BasePage.java` — explicit-wait helpers, URL helpers, `isNotDisplayed` (stale element treated as not displayed, RV-004), `satisfiesHttpsRequirement` and `isOnHttps` for the AC-008 check (TASK-005, TASK-024, AD-013).
- `src/test/java/com/orangehrm/pages/BasePageHttpsCheckTest.java` — 5 unit tests for the HTTPS decision logic (AC-008).
- `src/test/java/com/orangehrm/pages/LoginPage.java` — all login-page locators and actions; element and masking checks; FR-004 best-effort observation that never fails (TASK-008, TASK-010, TASK-019, DR-002, DR-004, DR-005; `open()` also applies the AC-007 pre-navigation refusal).
- `src/test/java/com/orangehrm/pages/LoginPageHttpsGuardTest.java` — 1 unit test: an `http` base URL without the override makes zero `get()` calls, using a recording WebDriver proxy (AC-007, added in commit e4a4c4b).
- `src/test/java/com/orangehrm/pages/DashboardPage.java` — dashboard URL check by `/dashboard/index` suffix (TASK-009, FR-001).
- `src/test/java/com/orangehrm/pages/ResetPasswordPage.java` — minimal placeholder, no navigation tests (TASK-011, DR-014).
- `src/test/java/com/orangehrm/hooks/Hooks.java` — Cucumber before/after hooks, failure screenshot, driver quit (TASK-006, AD-008).
- `src/test/java/com/orangehrm/hooks/HooksFailureScreenshotTest.java` — 4 unit tests for the screenshot seam (TASK-006, RV-004).
- `src/test/java/com/orangehrm/runner/TestRunner.java` — JUnit + Cucumber entry point, JSON and HTML output (TASK-007, DR-009).
- `src/test/java/com/orangehrm/stepdefinitions/LoginSteps.java` — Given/When/Then bindings for TS_LOG_001 to TS_LOG_010; no Selenium types (TASK-012 to TASK-016, TASK-020, TASK-024, RV-005).
- `src/test/resources/features/login.feature` — 10 scenarios tagged `@TS_LOG_###` with `@positive`, `@negative` or `@validation` (TASK-012 to TASK-016, TASK-020, DR-003).

Artifacts and reports:
- `artifacts/verification-report.md` — Step 7 verification report (TASK-022).
- `artifacts/CHANGELOG.md` — changelog entry for this change (TASK-023).
- `artifacts/pr-description.md` — this description.
- `generateDocs/implementation.md`, `generateDocs/review.md`, `generateDocs/verify.md` — per-step run logs.

Commit history on the source branch (base commit `86e11e0`, requirements):
- `2e958c2` — TASK-001, TASK-002, TASK-003, TASK-018.
- `ed3743c` — TASK-004 to TASK-011, TASK-017, TASK-019, TASK-024 (infrastructure and page objects).
- `7794ba4` — TASK-012 to TASK-016, TASK-020, TASK-024 (scenarios and steps).
- `4cd28ff` — removes stale "(Proposed)" wording from comments.
- `0578a41` — Step 6 review log.
- `f9bb437` — page.load.timeout set to 60 (RV-002).
- `6033c80` — failure-screenshot unit test and testable Hooks seam (TASK-006, RV-004).
- `ad1a0a4` — BasePage.isNotDisplayed treats a stale element as not displayed (RV-004).
- `f057a3c` — DashboardPage built once in the dashboard step (RV-005).
- `e4a4c4b` — NFR-002 zero-navigation unit test (AC-007, verify step).
- `7090d70`, `b3ab7c5` — Step 6 follow-up log and Step 7 verification report.

## Test Evidence
Run from the repository root with `mvn -B test`, in the Step 7 Verify run dated 2026-12-18 (+05:30). Environment: Windows 11, Google Chrome 158.0.8127.110 (headless, driver resolved by Selenium Manager), Apache Maven 3.9.9, JDK 21.0.4 with `maven.compiler.release` 11. Target: `https://opensource-demo.orangehrmlive.com/web/index.php/auth/login`. Single sequential run, no retries.

```
[INFO] Running com.orangehrm.config.ConfigReaderTest
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0 -- in com.orangehrm.config.ConfigReaderTest
[INFO] Running com.orangehrm.hooks.HooksFailureScreenshotTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.orangehrm.hooks.HooksFailureScreenshotTest
[INFO] Running com.orangehrm.pages.BasePageHttpsCheckTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 -- in com.orangehrm.pages.BasePageHttpsCheckTest
[INFO] Running com.orangehrm.pages.LoginPageHttpsGuardTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in com.orangehrm.pages.LoginPageHttpsGuardTest
[INFO] Running com.orangehrm.runner.TestRunner
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 190.1 s -- in com.orangehrm.runner.TestRunner
[INFO] Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```
Exit code 0. Cucumber JSON: all 10 scenarios PASSED.

| Scenario | Tag | Result |
| --- | --- | --- |
| TS_LOG_001 Login button | @positive | PASSED |
| TS_LOG_008 Enter key | @positive | PASSED |
| TS_LOG_002 wrong password | @negative | PASSED |
| TS_LOG_003 invalid username | @negative | PASSED |
| TS_LOG_004 both blank | @validation | PASSED |
| TS_LOG_005 username blank | @validation | PASSED |
| TS_LOG_006 password blank | @validation | PASSED |
| TS_LOG_007 masking | @validation | PASSED |
| TS_LOG_009 core elements | @validation | PASSED |
| TS_LOG_010 FR-004 indicator | @positive | PASSED (outcome: not observed, locator Not Found) |

Live-site behavior in this run: no page-load timeouts, no DNS errors, no `net::` errors, no retries.

Earlier runs, reported for transparency (recorded in `generateDocs/review.md`; their full output is not pasted here):
- Runs during Step 6 (review) had 1 to 3 demo-site page-load timeouts per run. Raising `page.load.timeout` to 60 seconds (commit `f9bb437`) followed from this.
- One full run during the Step 6 follow-up had 10 errors, `net::ERR_NAME_NOT_RESOLVED`, caused by a local DNS failure. The immediate re-run passed all tests. No test was retried automatically to hide a failure.

Unit tests (no browser, no network) were also run on their own: 24 tests, 0 failures.

## Known Limitations
1. **FR-004 is partially verifiable (not verified as observed behavior).** The authentication spinner was not observed during login submit. TS_LOG_010 logs `not observed (locator Not Found)` and never fails, per the user decision recorded in DR-002. A spinner on the dashboard after login does not count toward FR-004. The user decided this status at the Step 5 gate, and the Step 7 approval kept it as an open item.
2. **Employee role not tested (DR-006).** Only Admin credentials are available. The story's Employee behavior is Not Found and out of scope for this framework.
3. **Footer copyright locator is inferred.** The `.orangehrm-login-footer .orangehrm-copyright` locator is confirmed only by live passes of TS_LOG_009. There is no direct DOM specification (RV-004 in `generateDocs/review.md`).
4. **Priority: Not Found** for every FR and NFR.
5. **Dashboard URL prefix: Not Found.** Only the `/dashboard/index` suffix is asserted (FR-001).
6. **`ConfigReader.get` trims values.** A password with leading or trailing spaces would be altered silently. The committed value is unaffected. This is an open Nit, not changed in this step.
7. **Override path not exercised live.** `allow.insecure.base.url=true` is covered by unit tests only (`ConfigReaderTest`, `BasePageHttpsCheckTest`). The live run used the `https` base URL, so AC-008 passed in all 8 submit scenarios.
8. **FR-003 is verified through the input `type` attribute** (`password`), not through rendered pixels (AD-010).
9. **Shared demo site.** Earlier runs hit intermittent page-load timeouts and one local DNS failure (see Test Evidence). The Step 7 run was clean. Results may vary between runs because the site is shared and uncontrolled (DR-007).
10. **Stale upstream documents, synced in this PR at the user's request** (listed so reviewers see the doc-only edits):
    - `artifacts/requirements.md`: traceability statuses changed from "Pending review" to "Approved".
    - `artifacts/architecture.md`: scenario range updated from `TS_LOG_001..007` to `001..010`, and the revision header updated.
    - `artifacts/impl-plan.md`: TASK-021 and TASK-022 marked Done, TASK-023 In progress, and the next-task notes updated.
    - `.claude/CLAUDE.md`: the unit-test class note now lists the four unit-test classes instead of saying `ConfigReaderTest` is the only one.
11. **Credential in source.** `config.properties` contains the public OrangeHRM demo password. It is public test data, guarded so that it is used only for `opensource-demo.orangehrmlive.com` (DR-010). The invalid-credential literals are also in the feature file.
12. **Scope exclusions carried from requirements.md.** Role-specific dashboard content, the "Forgot your password?" destination, account lockout, rate limiting, session timeout and logout are out of scope. No CI pipeline is configured (DR-009).

## Traceability
| Req | AC | Task | Design review | Test (TS_LOG / unit) | Architecture |
| --- | --- | --- | --- | --- | --- |
| FR-001 | AC-001 | TASK-009, TASK-012 | DR-003 | TS_LOG_001, TS_LOG_008, TS_LOG_010 | AD-001, AD-003, AD-013 |
| FR-002 | AC-002 | TASK-010, TASK-011, TASK-016 | DR-003, DR-004, DR-005, DR-014 | TS_LOG_009 | AD-010 |
| FR-003 | AC-003 | TASK-010, TASK-015 | DR-010 | TS_LOG_007 (type attribute) | AD-010 |
| FR-004 | AC-004 | TASK-019, TASK-020 | DR-002, DR-003 | TS_LOG_010 (outcome logged; partial) | AD-005, AD-012 |
| FR-005 | AC-005 | TASK-013 | none | TS_LOG_002, TS_LOG_003 | AD-009 |
| FR-006 | AC-006 | TASK-014 | none | TS_LOG_004, TS_LOG_005, TS_LOG_006 | AD-005 |
| NFR-002 | AC-007 | TASK-002, TASK-003, TASK-018 | DR-001 | ConfigReaderTest (5 HTTPS cases), LoginPageHttpsGuardTest | AD-007, AD-013 |
| NFR-002 | AC-008 | TASK-024 | DR-015 | BasePageHttpsCheckTest (5), post-submit step in TS_LOG_001, 002, 003, 004, 005, 006, 008, 010 | AD-007, AD-013 |

Other design-review findings reflected in this PR: DR-007 (no automatic retry, fail fast), DR-008 and DR-016 (page-layer scheme checks, AD-013), DR-009 (Cucumber JSON and HTML reports, CI deferred), DR-010 (credential guard), DR-011 (order by FR number), DR-012 (pinned versions), DR-017 (AD references corrected). DR-006 is recorded as Known Limitation 2.

## Reviewer Checklist
- [ ] Each FR-001 to FR-006 and NFR-002 (AC-001 to AC-008) in the Traceability table maps to a passing test in the Test Evidence run.
- [ ] The Test Evidence block shows `Tests run: 34, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.
- [ ] The FR-004 partial status (Known Limitation 1) is accepted.
- [ ] No credentials appear in the diff beyond the public demo credential described in Known Limitation 11, and no credential values are logged.
- [ ] The NFR-002 guard refuses a non-`https` base URL without the override (AC-007), and the post-submit scheme check passes (AC-008).
- [ ] The entry in `artifacts/CHANGELOG.md` matches the changes in this PR.
- [ ] Known Limitations 2 to 12 are understood and acceptable.
- [ ] The upstream document sync listed in Known Limitation 10 matches the code and the verification report.

🤖 Generated with [Claude Code](https://claude.com/claude-code)
