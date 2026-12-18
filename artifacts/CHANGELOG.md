# Changelog

All notable changes to this project are documented in this file.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Selenium 4.27 / Cucumber 7.20 / JUnit 4.13 BDD test framework using the Page Object Model, targeting the OrangeHRM login page on the public demo site (TASK-001, TASK-004 to TASK-011).
- Ten Cucumber scenarios, TS_LOG_001 to TS_LOG_010, covering:
  - successful login by button and by Enter key (FR-001, AC-001);
  - login page core elements, presence and visibility only (FR-002, AC-002);
  - password masking through the input `type` attribute (FR-003, AC-003);
  - invalid-credential error (FR-005, AC-005);
  - required-field validation (FR-006, AC-006);
  - best-effort loading-indicator observation, partially verifiable (FR-004, AC-004).
- NFR-002 HTTPS-only base URL guard: a non-`https` `base.url` is refused before any browser navigation unless `allow.insecure.base.url=true` (AC-007), and the page reached after login submit must use `https` (AC-008).
- `ConfigReader` with `-D` > environment variable > properties file precedence, and a guard that refuses the committed demo password for non-demo hosts (TASK-002, TASK-018, AD-009).
- 24 unit tests that need no browser or network (ConfigReaderTest, BasePageHttpsCheckTest, HooksFailureScreenshotTest, LoginPageHttpsGuardTest).
- Cucumber JSON and HTML reports under `target/`, and a failure screenshot attached to failed scenarios (DR-009, AD-008).

### Changed
- Page-load timeout raised to 60 seconds for the shared demo site, with no automatic scenario retries (RV-002, DR-007).

### Security
- Credential values are never logged. The FR-004 check never fails a scenario. The NFR-002 guard fails closed by default (AC-007).
