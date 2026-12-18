Feature: OrangeHRM login
  As a registered user of OrangeHRM
  I want to log in securely
  So that I can reach my dashboard

  # FR-001 / AC-001, NFR-002 / AC-008
  @TS_LOG_001 @positive
  Scenario: TS_LOG_001 Successful login with valid credentials using the Login button
    Given the OrangeHRM login page is displayed
    When the user enters the configured valid credentials
    And the user clicks the Login button
    Then the Dashboard page is displayed
    And the page after submit is served over https

  # FR-001 / AC-001 (Enter key), NFR-002 / AC-008. Tag TS_LOG_008 is Proposed (DR-003).
  @TS_LOG_008 @positive
  Scenario: TS_LOG_008 Successful login with valid credentials using the Enter key
    Given the OrangeHRM login page is displayed
    When the user enters the configured valid credentials
    And the user presses the Enter key
    Then the Dashboard page is displayed
    And the page after submit is served over https

  # FR-005 / AC-005, NFR-002 / AC-008
  @TS_LOG_002 @negative
  Scenario: TS_LOG_002 Valid username with an invalid password shows an error
    Given the OrangeHRM login page is displayed
    When the user enters username "Admin" and password "wrongpass"
    And the user clicks the Login button
    Then the user stays on the login page
    And the error message "Invalid credentials" is displayed
    And the page after submit is served over https

  # FR-005 / AC-005, NFR-002 / AC-008
  @TS_LOG_003 @negative
  Scenario: TS_LOG_003 Invalid username with a valid password shows an error
    Given the OrangeHRM login page is displayed
    When the user enters username "InvalidUser" and password "admin123"
    And the user clicks the Login button
    Then the user stays on the login page
    And the error message "Invalid credentials" is displayed
    And the page after submit is served over https

  # FR-006 / AC-006, NFR-002 / AC-008
  @TS_LOG_004 @validation
  Scenario: TS_LOG_004 Both fields empty shows Required under each field
    Given the OrangeHRM login page is displayed
    When the user clicks the Login button
    Then "Required" is displayed under the Username field
    And "Required" is displayed under the Password field
    And the page after submit is served over https

  # FR-006 / AC-006, NFR-002 / AC-008
  @TS_LOG_005 @validation
  Scenario: TS_LOG_005 Empty Username with a Password entered shows Required under Username only
    Given the OrangeHRM login page is displayed
    When the user enters only the password "somepassword"
    And the user clicks the Login button
    Then "Required" is displayed under the Username field
    And no "Required" message is displayed under the Password field
    And the page after submit is served over https

  # FR-006 / AC-006, NFR-002 / AC-008
  @TS_LOG_006 @validation
  Scenario: TS_LOG_006 Username entered with an empty Password shows Required under Password only
    Given the OrangeHRM login page is displayed
    When the user enters only the username "Admin"
    And the user clicks the Login button
    Then "Required" is displayed under the Password field
    And no "Required" message is displayed under the Username field
    And the page after submit is served over https

  # FR-003 / AC-003 (AD-010)
  @TS_LOG_007 @validation
  Scenario: TS_LOG_007 Password characters are masked
    Given the OrangeHRM login page is displayed
    When the user enters only the password "maskedvalue"
    Then the Password field masks the entered characters

  # FR-002 / AC-002. Tag TS_LOG_009 is Proposed (DR-003); presence/visibility only (DR-004, DR-005 Proposed).
  @TS_LOG_009 @validation
  Scenario: TS_LOG_009 Login page shows its core elements
    Given the OrangeHRM login page is displayed
    Then the login page shows the logo, Username and Password fields with placeholders, the Login button, the Forgot your password link, and the footer with copyright and social links

  # FR-004 / AC-004 (best-effort, AD-012). Tag TS_LOG_010 is Proposed (DR-003).
  @TS_LOG_010 @positive
  Scenario: TS_LOG_010 Authentication loading indicator is observed on a best-effort basis
    Given the OrangeHRM login page is displayed
    When the user enters the configured valid credentials
    And the user clicks the Login button
    And the authentication loading indicator outcome is recorded
    Then the Dashboard page is displayed
    And the page after submit is served over https
