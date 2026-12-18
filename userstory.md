# OrangeHRM Login Functionality (Confluence PRD 1081345)

Source: pasted by the user from https://epam-team-dfbszi72.atlassian.net/wiki/spaces/RKcapstone/pages/1081345/OrangeHRM+Login+Functionality

This story defines login behavior and acceptance criteria for the Enhancement Codemie: HRMS Application Capstone Project. The application login page is available at OrangeHRM.

## Story Description
As a registered user (Admin/Employee) of the OrangeHRM system,
I want to securely log into the application using my credentials,
So that I can access my designated dashboard and perform role-based HR management tasks.

## Preconditions
- The user must have a valid registered account (e.g., default demo credentials: Username: Admin, Password: admin123).
- The OrangeHRM application server and database must be up and running.
- The user must have a modern web browser with internet access and navigate successfully to the login URL.
- JavaScript must be enabled in the browser.

## Acceptance Criteria

### AC1: UI Elements & Display
- AC1.1: The login page must load correctly with all core elements visible:
  - Company Logo / Branding banner.
  - Username input field with placeholder text (e.g., "Username").
  - Password input field with placeholder text (e.g., "Password").
  - "Login" submit button.
  - "Forgot your password?" link.
  - Footer with OrangeHRM copyright and social links.
- AC1.2: The password input field must mask the entered characters (displaying dots or asterisks) for security.

### AC2: Successful Login (Positive Flow)
- AC2.1: When a user enters a valid registered Username and valid Password and clicks the "Login" button (or presses Enter), the system authenticates the user successfully.
- AC2.2: Upon successful authentication, the user is redirected to the dashboard page (.../dashboard/index).
- AC2.3: A loading spinner or indicator should appear during the authentication request process.

### AC3: Unsuccessful Login (Negative Flows)
- AC3.1: Invalid Credentials: If the user enters an invalid username or incorrect password and attempts to log in, the system remains on the login page and displays an error message: "Invalid credentials".
- AC3.2: Empty Fields Validation:
  - If the username field is left blank and the user submits, a validation message "Required" must appear below the username field.
  - If the password field is left blank and the user submits, a validation message "Required" must appear below the password field.

## Test Scenarios

| Test ID | Test Scenario | Expected Result | Type |
|---------|---------------|-----------------|------|
| TS_LOG_001 | Verify successful login with valid Admin credentials (Admin / admin123). | User is successfully logged in and redirected to the Dashboard page. | Positive |
| TS_LOG_002 | Verify login failure with valid username and invalid password (Admin / wrongpass). | System stays on the login page and displays the error banner: "Invalid credentials". | Negative |
| TS_LOG_003 | Verify login failure with invalid username and valid password (InvalidUser / admin123). | System stays on the login page and displays the error banner: "Invalid credentials". | Negative |
| TS_LOG_004 | Verify form validation when submitting with both fields empty. | Inline validation error "Required" is displayed under both Username and Password fields. | Validation |
| TS_LOG_005 | Verify form validation when leaving Username empty and entering a password. | Inline validation error "Required" is displayed under the Username field. | Validation |
| TS_LOG_006 | Verify form validation when entering a username and leaving Password empty. | Inline validation error "Required" is displayed under the Password field. | Validation |
| TS_LOG_007 | Verify password masking functionality. | Characters entered into the password field are masked (hidden). | Security / UI |
