# Architecture

## Overview
The deliverable is a Selenium WebDriver + Java + Cucumber BDD test automation framework, using the Page Object Model, that verifies the OrangeHRM login page (FR-001 to FR-006) over HTTPS. There is no application source under test. Gherkin scenarios call step definitions, which call page objects, which drive a thread-local browser against the public OrangeHRM demo site. Configuration comes from `ConfigReader`, and `Hooks` manage the driver lifecycle and failure screenshots.

## Architectural Goals and Drivers
Source: `artifacts/requirements.md` (FR-001..FR-006, NFR-002, AC-001..AC-008, TS_LOG_001..010); `artifacts/design-review.md` (DR-001, DR-002, DR-015, DR-016, DR-017 resolved by the user). Revision 4.

| Driver | Architectural consequence |
| --- | --- |
| FR-001 (valid login, Login click or Enter, redirect to `/dashboard/index`) | `LoginPage` exposes both submit paths; `DashboardPage` verifies the URL suffix. |
| FR-002 (login page core elements) | `LoginPage` exposes presence checks for logo/branding, both inputs and placeholders, Login button, "Forgot your password?" link, and footer copyright/social links. |
| FR-003 (password masking) | `LoginPage` reads the Password input's `type` attribute. Masking is verified through the DOM attribute, not through pixels. |
| FR-004 (loading indicator; partially verifiable, AC-004) | `LoginPage` provides a short explicit wait that observes the indicator on a best-effort basis. If not observed, the result is recorded as "not observed" and the scenario does not fail (DR-002, AD-012). Locator and timing are Not Found. |
| FR-005 (Invalid credentials) | `LoginPage` exposes the error message text and the current-URL check. |
| FR-006 (Required validation) | `LoginPage` exposes per-field validation messages (Username, Password). |
| NFR-002 (HTTPS-only base URL, AC-007, AC-008) | `ConfigReader.getBaseUrl()` fails closed unless `base.url` is `https`, unless `allow.insecure.base.url=true`. Traced in AD-007 (DR-001 resolved). NFR-001 is unassigned in requirements. Other NFRs: Not Found. |

## Recommended Architecture
A layered test framework with a single direction of dependency:

1. **Specification layer**: `login.feature`, with scenarios tagged `@TS_LOG_001`..`@TS_LOG_007` plus new tags `@TS_LOG_008` and up for FR-002, FR-004 and the Enter submit path (DR-003; assigned in Step 5 as `@TS_LOG_008` Enter-key submit, `@TS_LOG_009` page elements, `@TS_LOG_010` FR-004; 001..007 never renumbered), plus `@positive`/`@negative`/`@validation`.
2. **Binding layer**: `LoginSteps` has no Selenium calls.
3. **Page layer**: `LoginPage`, `DashboardPage`, `ResetPasswordPage`, all extending `BasePage` (explicit waits only).
4. **Infrastructure layer**: `DriverManager` (ThreadLocal WebDriver), `Hooks` (lifecycle, screenshots), `ConfigReader` (configuration and HTTPS guard, NFR-002), `TestRunner` (JUnit + Cucumber).

Confirmed decisions are recorded as AD-### in the Technology Choices table.

## Component Diagram
```mermaid
flowchart TD
    Feature["login.feature<br/>@TS_LOG_001..010"] --> Runner["TestRunner<br/>JUnit + Cucumber"]
    Runner --> Steps["LoginSteps"]
    Runner --> Hooks["Hooks<br/>@Before / @After"]
    Steps --> LoginPage["LoginPage"]
    Steps --> DashPage["DashboardPage"]
    Steps --> ResetPage["ResetPasswordPage"]
    LoginPage --> Base["BasePage<br/>explicit waits"]
    DashPage --> Base
    ResetPage --> Base
    Base --> DM["DriverManager<br/>ThreadLocal WebDriver"]
    Hooks --> DM
    Hooks --> Config["ConfigReader"]
    DM --> Config
    Steps --> Config
    Config --> Props["config.properties<br/>-D / env / file"]
    DM --> Browser["Chrome / Firefox / Edge"]
    Browser -->|HTTPS| SUT["OrangeHRM demo site<br/>(external, not in repo)"]
```

## Key Components and Responsibilities
| Component | Responsibility | FR/NFR |
| --- | --- | --- |
| `login.feature` | Gherkin scenarios for TS_LOG_001..010, tagged by ID and type | FR-001..FR-006 |
| `TestRunner` | JUnit + Cucumber entry point; discovers features and binds `com.orangehrm.stepdefinitions` | FR-001..FR-006 |
| `LoginSteps` | Given/When/Then bindings. Delegates to pages and makes assertions. No Selenium calls. Calls page-layer URL checks only, including the HTTPS scheme check (AD-013) | FR-001, FR-005, FR-006 |
| `LoginPage` | Locators and actions for username, password, Login button, Enter submit, "Forgot your password?" link, error message, inline "Required" messages, logo, footer, loading indicator (best-effort, non-failing, AD-012). Current-URL scheme/suffix checks are exposed through `DashboardPage`/`BasePage` (AD-013) | FR-001..FR-006; FR-004 (partial); NFR-002 |
| `DashboardPage` | Confirms the post-login URL ends in `/dashboard/index` | FR-001 |
| `ResetPasswordPage` | Present in the codebase. Only link presence is in scope (FR-002); destination behavior is out of scope | FR-002 |
| `BasePage` | Shared explicit-wait helpers; no implicit wait | FR-001, FR-004, FR-005, FR-006 |
| `DriverManager` | ThreadLocal WebDriver creation and teardown (chrome, firefox, edge); headless option | FR-001..FR-006 |
| `Hooks` | `@Before` driver setup. `@After` failure screenshot attached to the scenario, then driver quit | FR-001..FR-006 |
| `ConfigReader` | Singleton configuration: `-D` property, then environment variable, then `config.properties`. Fails closed unless `base.url` is `https` (unless `allow.insecure.base.url=true`). Refuses the committed demo password unless the host is the public demo host | FR-001; NFR-002 |
| `config.properties` | `base.url`, `browser`, `headless`, `explicit.wait`, `page.load.timeout`, `valid.username`, `valid.password` | FR-001 |
| `ConfigReaderTest` | Unit tests for ConfigReader security guards | NFR-002 (AC-007) |

## Data Flow
```mermaid
sequenceDiagram
    participant R as TestRunner
    participant H as Hooks
    participant S as LoginSteps
    participant P as LoginPage
    participant D as DashboardPage
    participant C as ConfigReader
    participant M as DriverManager
    participant W as OrangeHRM (HTTPS)
    R->>H: @Before scenario
    H->>C: browser, headless, timeouts
    H->>M: create WebDriver (ThreadLocal)
    S->>C: getBaseUrl (HTTPS guard, NFR-002)
    S->>P: open login page
    P->>W: GET login page
    W-->>P: page (FR-002 elements)
    S->>P: enter credentials, submit (click or Enter)
    P->>W: POST authentication
    P-->>S: loading indicator observed or "not observed" (FR-004, non-failing)
    alt valid credentials (FR-001)
        W-->>D: redirect to /dashboard/index
        S->>D: assert URL suffix and https scheme (page-layer checks)
    else invalid credentials (FR-005)
        W-->>P: stay on login, "Invalid credentials"
        S->>P: assert message and URL
    else blank field (FR-006)
        W-->>P: inline "Required" below blank field
        S->>P: assert per-field messages
    end
    R->>H: @After scenario
    H->>H: screenshot on failure
    H->>M: quit driver
```

## Technology Choices
| Decision | Choice | Rationale | Trade-offs |
| --- | --- | --- | --- |
| AD-001: Test architecture | Page Object Model with thin step definitions | Mandated by `CLAUDE.md`; isolates locators from steps (FR-001..FR-006) | More classes than inline Selenium |
| AD-002: Language and build | Java 11+ with Maven | Mandated by `CLAUDE.md`; dependencies resolved from `pom.xml` | Heavier than scripting languages |
| AD-003: BDD framework | Cucumber (JUnit runner) with Gherkin features tagged `@TS_LOG_###` | Scenarios map one-to-one to TS_LOG_001..010 and FR/AC IDs | Gherkin adds a step-binding layer |
| AD-004: Browser automation | Selenium WebDriver; chrome, firefox, edge selectable via `browser` | Mandated by `CLAUDE.md`; the requirements only say "modern web browser" | Browser coverage beyond these three is Not Found |
| AD-005: Synchronization | Explicit waits only in `BasePage`; no implicit wait | "Not displayed" assertions (for example error absent) avoid implicit-wait cost; reduces flakiness for FR-004 | Each wait must be coded deliberately |
| AD-006: Driver lifecycle | `DriverManager` with `ThreadLocal<WebDriver>`, managed by `Hooks` | Safe for parallel runs; no shared sessions | Slightly more setup code |
| AD-007: Configuration and transport security | `ConfigReader` precedence `-D` > env var > file; HTTPS enforced in `getBaseUrl()` and re-asserted after submit through a page-layer check invoked by `LoginSteps` (AD-013) | Traces to NFR-002 / AC-007 (pre-navigation refusal) and AC-008 (post-submit URL scheme is exactly `https`, scenario fails otherwise; DR-001, DR-015 resolved by the user) | Blocks local non-TLS targets unless explicitly overridden |
| AD-008: Failure diagnostics | Screenshot attached to the Cucumber scenario in `Hooks` on failure | Debuggability of failures in FR-001..FR-006 | Screenshots only; other log formats Not Found |
| AD-009: Test data | Credentials from `ConfigReader` (`valid.username`, `valid.password`); invalid-credential values from the feature file | Story data: Admin / admin123 (FR-001), Admin / wrongpass and InvalidUser / admin123 (FR-005) | Demo password committed in properties; guarded by `ConfigReader` |
| AD-010: Masking verification | Assert the Password input's `type` attribute is `password` | FR-003 asks for masked characters; the DOM attribute is a deterministic check | Does not verify rendered pixels |
| AD-011: Scope of "Forgot your password?" | Verify link presence only; no flow tests | Out of Scope in `requirements.md` | `ResetPasswordPage` stays minimal |
| AD-012: FR-004 assertion mode | Best-effort, non-failing check in `LoginPage` with a short explicit wait; outcome recorded as observed or "not observed" | FR-004 is partially verifiable (AC-004, DR-002 resolved by the user); a hard assertion would be flaky on a remote site | FR-004 is reported as partially verifiable; a regression in the indicator will not fail the suite |
| AD-013: URL and scheme checks in the page layer | Expose current-URL scheme and suffix checks through `DashboardPage`/`BasePage` (for example `isOnHttps()`, `urlEndsWith()`); `LoginSteps` only calls them (DR-008; accepted by the user, DR-016) | Keeps steps thin per AD-001; avoids duplicated URL logic; implements the NFR-002 post-submit check (AC-008) | One more page-layer method set |

## SDLC Pipeline Components
| Type | Name | Purpose |
| --- | --- | --- |
| Agent | Requirements, Architect, Design Review, Planner, Implementation, Review, Verify, PR (`.claude/agents/*.agent.md`) | One agent per step (1 to 8); each invokes its skill |
| Skill | `write-requirements`, `design-architecture`, `design-review`, `plan-implementation`, `implement-task`, `code-review`, `verify-implementation`, `create-pr`, `read-user-story`, `sdlc-traceability` | Workflow detail for each step; traceability keeps IDs stable |
| Rule | `code-quality.md` (`**/*.java`, `**/*.feature`), `tests.md` (test sources and features), `sdlc-artifacts.md` (`artifacts/**/*.md`) | Path-scoped standards applied automatically |
| Command | `/orchestrator.prompt` | Pipeline entry point; state in `artifacts/ORCHESTRATION_LOG.md` |
| Hook (Claude Code) | Not Found | `CLAUDE.md` lists no pipeline hooks. The `Hooks.java` class is a Cucumber hook, not a pipeline hook |

## Security Considerations
- **Transport:** `ConfigReader.getBaseUrl()` fails closed unless the scheme is `https`. The post-submit scheme check lives in the page layer and is invoked by `LoginSteps` (AD-007, AD-013). Traces to NFR-002.
- **Secrets:** Credentials resolve from `-D` or environment variables (for example `VALID_PASSWORD`) ahead of the properties file. `getValidPassword()` refuses the committed demo password unless `base.url` targets the public demo host.
- **Input handling:** Invalid-credential inputs are test data only. No user-supplied data reaches a shell, file path, or query.
- **Credential handling (DR-010):** The `ConfigReader` guard is kept. The demo credential is public test data and is documented as such. Failure screenshots are taken with the Password input masked (`type=password`, AD-010).
- **Logging:** Credentials must not appear in logs or reports. This is a design constraint on implementation, enforced by `code-quality.md`.
- **Authentication and authorisation under test:** Handled by OrangeHRM. This framework only observes the outcomes (FR-001, FR-005). Employee role is out of scope (DR-006).

## Reliability and Observability
- **Timeouts:** `explicit.wait` and `page.load.timeout` come from `config.properties`. Values are set in that file, not in this document.
- **Isolation:** Each scenario gets a fresh driver (AD-006) and `Hooks` always quit it, including after failure.
- **Observability:** Cucumber JSON and HTML reports under `target/`, read by the Verify Agent (DR-009), plus a failure screenshot (AD-008).
- **Retries and unreachable host:** No automatic scenario retry (flakiness is addressed through explicit waits, AD-005), because retries can mask real defects (DR-007). The suite fails fast with a clear message when `base.url` is unreachable.

## Scalability and Performance
- The suite can run in parallel through Surefire forking or parallel Cucumber runners, because the driver is thread-local (AD-006).
- The main bottlenecks are browser startup and the public demo site's response time and rate limits. Demo-site limits are Not Found.
- Default execution is sequential or low parallelism until demo-site limits are measured, because all scenarios share one Admin account and one host (DR-007).
- No performance targets exist in the requirements.

## Deployment
- Build and run: `mvn clean install -DskipTests`, then `mvn test`. Optional overrides: `-Dcucumber.filter.tags`, `-Dbrowser`, `-Dheadless`.
- No packaged artifact and no application server. The framework runs on a developer machine or a CI agent that has JDK 11+, Maven, and a browser.
- CI/CD pipeline: deferred, out of scope for now (DR-009). No CI configuration is referenced.
- Selenium, Cucumber and JUnit versions are pinned in `pom.xml`; driver binaries are resolved by Selenium Manager (DR-012).

## Assumptions and Constraints
- Confirmed: `base.url` = `https://opensource-demo.orangehrmlive.com/web/index.php/auth/login` (user-provided; satisfies NFR-002 / AC-007).
- Assumption: the demo credentials Admin / admin123 are valid on the target instance (from `requirements.md`).
- Assumption: "Invalid credentials" and "Required" are single, consistent messages (from `requirements.md`).
- Assumption: the three browsers in AD-004 satisfy "modern web browser".
- Confirmed (DR-004): placeholder checks assert the placeholder attribute is non-empty. Exact strings "Username" and "Password" are a secondary check, enabled only if the user later confirms them.
- Confirmed (DR-005): logo, footer copyright and social links are checked for presence and visibility only (logo/branding element, non-empty copyright text, at least one social link). No link-target, asset or exact-content checks.
- Confirmed (DR-006): the Employee role is out of scope. It is recorded as a known limitation in the verify report. An Employee credentials pair is added only if the user supplies one.
- Confirmed (DR-011): FR priority is Not Found; planning order is by FR number, FR-001 first.
- Confirmed (DR-013, DR-014): no pipeline hooks are added, and `ResetPasswordPage` stays minimal with no navigation tests (AD-011).
- Constraint: the system under test is external (public demo host over HTTPS) and not controllable. It may change or be unavailable.
- Constraint: `CLAUDE.md` mandates Selenium, Java, Cucumber, POM, explicit waits, and no inline Selenium in steps.
- Constraint: NFR-002 (HTTPS-only) is the only NFR defined in `requirements.md`; NFR-001 is unassigned.
- Constraint: FR-004 is partially verifiable and non-failing (AD-012).

## Risks and Mitigations
| Risk | Likelihood | Impact | Mitigation |
| --- | --- | --- | --- |
| Public demo site changes its UI, locators, or credentials | Medium | High | Keep locators only in page objects; use configurable credentials (AD-009) |
| Demo site is down or slow | Medium | Medium | Explicit waits and configured timeouts (AD-005); no automatic retry (DR-007); fail fast when unreachable |
| Loading indicator (FR-004) is too brief to observe reliably | High | Low | Resolved by AD-012: best-effort, non-failing check; the Verify report marks FR-004 partially verifiable |
| Committed demo password exposes a secret-like value | Low | Low | `ConfigReader` guard and env/`-D` override (AD-007) |
| Shared state in parallel runs | Low | Medium | ThreadLocal driver (AD-006) |

## Open Questions
1. ~~NFR-002 and HTTPS~~ Resolved (DR-001): NFR-002 and AC-007 exist in requirements; see AD-007.
2. ~~Login page URL~~ Resolved (user-provided): `base.url` is `https://opensource-demo.orangehrmlive.com/web/index.php/auth/login`.
3. ~~FR-004 loading indicator~~ Resolved (DR-002): best-effort, non-failing; see AD-012. Locator and duration remain Not Found.
4. ~~Placeholder text~~ Resolved (DR-004): non-empty check.
5. ~~Employee role~~ Resolved (DR-006): out of scope.
6. ~~FR-002 logo, footer, social links~~ Resolved (DR-005): presence and visibility only.
7. ~~Priority~~ Priority remains Not Found; planning order is by FR number (DR-011).
8. ~~CI/CD, reporting, retry~~ Resolved (DR-007, DR-009): JSON/HTML reports, no retry, CI deferred.

## Confirmed Design-Review Decisions
Accepted by the user (see `artifacts/design-review.md`) and applied in the sections named. No new AD IDs are required.

| ID | Decision | Applied in |
| --- | --- | --- |
| DR-003 | New `@TS_LOG_008+` tags for FR-002, FR-004, and the Enter submit path (assigned in Step 4) | Recommended Architecture |
| DR-004 | Placeholder non-empty check; exact text secondary | Assumptions |
| DR-005 | Logo, footer, social links: presence and visibility only | Assumptions |
| DR-006 | Employee role out of scope; known limitation in verify report | Assumptions |
| DR-007 | No automatic retry; low parallelism; fail fast when unreachable | Reliability, Scalability |
| DR-009 | Cucumber JSON and HTML reports under `target/`; CI deferred | Reliability, Deployment |
| DR-010 | Keep guard; never log credentials; demo credential is public test data | Security Considerations |
| DR-011 | Order by FR number; `base.url` confirmed | Assumptions |
| DR-012 | Pin Selenium, Cucumber, JUnit versions; use Selenium Manager | Deployment |
| DR-013, DR-014 | No change | Assumptions |

## Revision History
- Revision 4: all remaining design-review proposals (DR-003..DR-007, DR-009..DR-014) accepted by the user and moved from proposed to confirmed. No new AD IDs; AD IDs unchanged.
- Revision 3: DR-016 ratified (AD-013 accepted, no longer provisional). DR-017 fixed: AD-012 citations corrected to AD-013 in the `LoginSteps` row, `LoginPage` row and AD-007. DR-015: AC-008 traced in AD-007 and AD-013; the "no AC" risk is removed. `base.url` recorded; Open Question 2 closed. AD IDs unchanged.
- Revision 2: DR-001 and DR-002 applied (NFR-002 traceability, AD-007 update, AD-012). DR-008 applied as AD-013. AD-001..AD-011 IDs unchanged.
