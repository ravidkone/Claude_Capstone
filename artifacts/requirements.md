# Requirements

## User Story Reference
Source: Confluence PRD 1081345, "OrangeHRM Login Functionality". Confluence was unreachable, so the story was pasted by the user and saved as `userstory.md` (read-user-story local fallback).

> As a registered user (Admin/Employee) of the OrangeHRM system, I want to securely log into the application using my credentials, so that I can access my designated dashboard and perform role-based HR management tasks.

## Business Objective
Registered users can authenticate with their credentials and reach their dashboard to perform role-based HR tasks.

## Functional Requirements

### FR-001: Successful login with valid credentials
**Statement:** When a registered user enters a valid Username and a valid Password on the OrangeHRM login page and either clicks the "Login" button or presses Enter, the system shall authenticate the user and redirect the browser to the Dashboard page, whose URL ends in `/dashboard/index`.
**Source:** userstory.md (AC2.1, AC2.2; TS_LOG_001)
**Priority:** Not Found

### FR-002: Login page core elements
**Statement:** When a user navigates to the OrangeHRM login page, the system shall display the company logo/branding banner, a Username input field with placeholder text, a Password input field with placeholder text, a "Login" submit button, a "Forgot your password?" link, and a footer with the OrangeHRM copyright and social links.
**Source:** userstory.md (AC1.1)
**Priority:** Not Found

### FR-003: Password masking
**Statement:** When a user enters characters into the Password input field, the system shall mask each entered character as a dot or an asterisk so the characters are not shown in plain text.
**Source:** userstory.md (AC1.2; TS_LOG_007)
**Priority:** Not Found

### FR-004: Authentication loading indicator
**Statement:** When a user submits the login form and the authentication request is in progress, the system shall display a loading spinner or indicator.
**Verifiability:** Partially verifiable. The indicator check is best-effort. If the indicator is not observed, the check is recorded as not observed and does not fail the scenario (DR-002).
**Source:** userstory.md (AC2.3)
**Priority:** Not Found

### FR-005: Invalid credentials error
**Statement:** When a user submits the login form with an invalid Username or an incorrect Password, the system shall remain on the login page and display the error message "Invalid credentials".
**Source:** userstory.md (AC3.1; TS_LOG_002, TS_LOG_003)
**Priority:** Not Found

### FR-006: Required-field validation on empty fields
**Statement:** When a user submits the login form with the Username field blank or the Password field blank, the system shall display the validation message "Required" below each blank field.
**Source:** userstory.md (AC3.2; TS_LOG_004, TS_LOG_005, TS_LOG_006)
**Priority:** Not Found

## Non-Functional Requirements

### NFR-002: HTTPS-only base URL
**Statement:** The test framework shall refuse to navigate to a base URL whose scheme is not `https`. It shall fail with an error before any browser navigation occurs. The only exception is when the configuration key `allow.insecure.base.url` is set to `true`, which is an explicit override for a local non-TLS sandbox. After the login form is submitted, the framework shall also verify that the resulting page URL scheme is `https`, unless that override is set.
**Measurable targets:**
- Base URL with an `http` scheme and no override: the framework raises an error and makes zero browser navigations.
- Base URL with an `https` scheme: the framework accepts it.
- Base URL with an `http` scheme and `allow.insecure.base.url=true`: the framework accepts it.
- Override not set: after the login form is submitted, the resulting page URL scheme is exactly `https`; otherwise the scenario fails (AC-008).
**Source:** CLAUDE.md (NFR-002 reference and guard description); DR-001 (High, resolved by user); DR-015 (resolved by user, post-submit check). Not defined in userstory.md.
**Priority:** Not Found

## Acceptance Criteria

### AC-001 (FR-001)
**Given** the OrangeHRM login page is displayed and the user has a valid registered account (demo example from the story: Username `Admin`, Password `admin123`)
**When** the user enters the valid Username and Password and clicks "Login" or presses Enter
**Then** the system authenticates the user and the browser navigates to a URL ending in `/dashboard/index` (the Dashboard page)

### AC-002 (FR-002)
**Given** the user navigates to the OrangeHRM login page
**When** the page finishes loading
**Then** the page displays the company logo/branding banner, a Username input field with placeholder text (story example: "Username"), a Password input field with placeholder text (story example: "Password"), a "Login" submit button, a "Forgot your password?" link, and a footer with the OrangeHRM copyright and social links

### AC-003 (FR-003)
**Given** the OrangeHRM login page is displayed
**When** the user types characters into the Password input field
**Then** the typed characters are displayed masked (as dots or asterisks) and not in plain text

### AC-004 (FR-004)
**Given** the user has submitted the login form
**When** the authentication request is in progress
**Then** a loading spinner or indicator is displayed. This check is best-effort: if the indicator is not observed, the result is recorded as "not observed" and the scenario does not fail.

### AC-005 (FR-005)
**Given** the OrangeHRM login page is displayed and the user enters an invalid Username with a valid Password (story example: `InvalidUser` / `admin123`) or a valid Username with an incorrect Password (story example: `Admin` / `wrongpass`)
**When** the user submits the login form
**Then** the browser stays on the login page and the error message "Invalid credentials" is displayed

### AC-006 (FR-006)
**Given** the OrangeHRM login page is displayed and the Username field, the Password field, or both are left blank
**When** the user submits the login form
**Then** the validation message "Required" is displayed below each blank field

### AC-007 (NFR-002)
**Given** the configured base URL uses the `http` scheme and the override `allow.insecure.base.url` is not set to `true`
**When** the framework resolves the base URL before starting a browser session
**Then** the framework raises an error and does not navigate the browser to the base URL

### AC-008 (NFR-002)
**Given** the override `allow.insecure.base.url` is not set to `true` and the user has submitted the login form
**When** the browser finishes loading the page that follows the login submit
**Then** the URL scheme of that page is exactly `https`; if it is not, the scenario fails

## Source Coverage
| Source ID | Story content (summary) | Covered by | Status |
| --- | --- | --- | --- |
| AC1.1 | Login page shows logo/branding, Username field, Password field, "Login" button, "Forgot your password?" link, footer with copyright and social links | FR-002 / AC-002 | Mapped, pending review |
| AC1.2 | Password input masks entered characters (dots or asterisks) | FR-003 / AC-003; TS_LOG_007 | Mapped, pending review |
| AC2.1 | Valid credentials + "Login" click or Enter authenticates the user | FR-001 / AC-001 | Mapped, pending review |
| AC2.2 | Successful authentication redirects to the dashboard (`.../dashboard/index`) | FR-001 / AC-001 | Mapped, pending review |
| AC2.3 | Loading spinner or indicator appears during authentication | FR-004 / AC-004 (partially verifiable; no TS_LOG tag in story: Not Found) | Mapped, pending review |
| AC3.1 | Invalid username or password keeps the user on the login page and shows "Invalid credentials" | FR-005 / AC-005; TS_LOG_002, TS_LOG_003 | Mapped, pending review |
| AC3.2 | Blank Username or blank Password on submit shows "Required" under the respective field | FR-006 / AC-006; TS_LOG_004, TS_LOG_005, TS_LOG_006 | Mapped, pending review |
| TS_LOG_001 | Valid Admin / admin123 logs in and reaches Dashboard (Positive) | FR-001 / AC-001 | Mapped, pending review |
| TS_LOG_002 | Admin / wrongpass shows error banner "Invalid credentials" (Negative) | FR-005 / AC-005 | Mapped, pending review |
| TS_LOG_003 | InvalidUser / admin123 shows error banner "Invalid credentials" (Negative) | FR-005 / AC-005 | Mapped, pending review |
| TS_LOG_004 | Both fields empty shows "Required" under Username and Password (Validation) | FR-006 / AC-006 | Mapped, pending review |
| TS_LOG_005 | Username empty, password entered shows "Required" under Username (Validation) | FR-006 / AC-006 | Mapped, pending review |
| TS_LOG_006 | Username entered, Password empty shows "Required" under Password (Validation) | FR-006 / AC-006 | Mapped, pending review |
| TS_LOG_007 | Entered password characters are masked (Security / UI) | FR-003 / AC-003 | Mapped, pending review |
| CLAUDE.md NFR-002 | HTTPS-only base URL guard with `allow.insecure.base.url` override (not in userstory.md) | NFR-002 / AC-007, AC-008 | Mapped, pending review (DR-001 and DR-015 resolved) |

## Traceability
| ID | Source | Status |
| --- | --- | --- |
| FR-001 | userstory.md (AC2.1, AC2.2, TS_LOG_001) | Approved |
| AC-001 | FR-001 | Approved |
| FR-002 | userstory.md (AC1.1) | Approved |
| AC-002 | FR-002 | Approved |
| FR-003 | userstory.md (AC1.2, TS_LOG_007) | Approved |
| AC-003 | FR-003 | Approved |
| FR-004 | userstory.md (AC2.3); partially verifiable (DR-002) | Approved |
| AC-004 | FR-004 | Approved |
| FR-005 | userstory.md (AC3.1, TS_LOG_002, TS_LOG_003) | Approved |
| AC-005 | FR-005 | Approved |
| FR-006 | userstory.md (AC3.2, TS_LOG_004, TS_LOG_005, TS_LOG_006) | Approved |
| AC-006 | FR-006 | Approved |
| NFR-002 | CLAUDE.md (NFR-002 reference); DR-001; DR-015 | Approved |
| AC-007 | NFR-002 | Approved |
| AC-008 | NFR-002 (post-submit HTTPS check, DR-015) | Approved |

## Confirmed Decisions
- Story source is `userstory.md` (Confluence unreachable).
- The user approved Step 1 and chose to split the remaining story content into additional FRs (FR-002 and later) instead of leaving it out of scope.
- FR-001 and AC-001 are unchanged from the first draft. FR-001 to FR-003, FR-005, and FR-006 and their IDs are unchanged in this revision.
- FR-002 to FR-006 cover AC1.1, AC1.2 (TS_LOG_007), AC2.3, AC3.1 (TS_LOG_002, TS_LOG_003), and AC3.2 (TS_LOG_004 to TS_LOG_006). Each has its own AC-### that cites its FR and source IDs.
- DR-001 (High) resolved by user: NFR-002 (HTTPS-only base URL) is added. Its statement follows the guard in CLAUDE.md. Its acceptance criterion is AC-007.
- DR-002 (High) resolved by user: FR-004 is marked partially verifiable. The loading-indicator check is best-effort and does not fail the scenario when the indicator is not observed. AC-004 reflects this.
- DR-015 resolved by user: AC-008 under NFR-002 checks that, after the login submit, the page URL scheme is exactly `https`, and the scenario fails otherwise. This closes the post-submit AC gap.
- Login page URL (user-provided): `https://opensource-demo.orangehrmlive.com/web/index.php/auth/login`. This is the value of `base.url`.
- The dashboard URL prefix is unchanged from the story (`.../dashboard/index`). The user did not provide a prefix.

## Assumptions
- The demo credentials in the story (Admin / admin123) are valid test data for the target OrangeHRM instance.
- "Error banner" (TS_LOG_002, TS_LOG_003) and "error message" (AC3.1) refer to the same "Invalid credentials" message.
- "Required" in AC3.2 and TS_LOG_004 to TS_LOG_006 is the same inline validation message.
- FR-006 combines the two AC3.2 bullets (Username blank, Password blank) into one behavior, since both show the same "Required" message under the blank field.
- The placeholder texts "Username" and "Password" are the story's examples ("e.g."), so AC-002 uses them as examples.
- NFR-002's fail-closed default when `allow.insecure.base.url` is unset is taken from the CLAUDE.md description of `ConfigReader.getBaseUrl()`.

## Open Questions
1. **Placeholder text:** Are "Username" and "Password" the exact required placeholder strings, or examples? The story writes "e.g.".
2. **Priority:** Not Found for all FRs and NFRs. The story does not state one.
3. **Employee role:** Not Found. Only Admin / admin123 is provided, so no Employee test credentials exist. The story says "Admin/Employee" but gives no Employee-specific behavior.
4. **Authentication indicator (FR-004):** Locator and duration are Not Found. No appearance or element spec is given. The story says "should appear", and this draft uses "shall" per the skill.
5. **Logo, footer, and social links (FR-002):** Not Found. No targets, assets, or content specified.
6. **Dashboard URL prefix:** Not Found. The story writes `.../dashboard/index` with the prefix elided.
7. **Error and validation placement:** Not Found beyond "error banner" (TS_LOG_002, TS_LOG_003) and "below the field" (AC3.2). The story does not give exact placement or styling.
8. **NFR-001 numbering:** Unassigned. No content for NFR-001 exists in the story, CLAUDE.md, or the resolved findings. It is left unassigned rather than invented.
9. **Lockout, rate limiting, session timeout, password reset behavior:** Not Found in the story.

## Out of Scope
- Role-specific dashboard content and HR management tasks (the story mentions role-based tasks but does not define them).
- Behavior of the "Forgot your password?" link beyond its presence (FR-002); destination and flow are Not Found.
- Account lockout, rate limiting, session timeout, and logout.
- Browser compatibility matrix beyond "modern web browser" (story precondition only).
- Server and database availability (story precondition, not a requirement).
- Non-functional requirements other than NFR-002 (for example performance or accessibility) are not stated in the story and are not added.
