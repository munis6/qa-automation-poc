Feature: SauceDemo Login Page Validation
  @smoke
  Scenario: Verify login page elements are present and actionable
    Given I open the SauceDemo login page
    Then the username field should be displayed, enabled, and visible
    And the password field should be displayed, enabled, and visible
    And the login button should be displayed and enabled
