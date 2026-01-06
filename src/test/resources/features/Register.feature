Feature: Registration functionality

  Scenario: User creates an account with valid credentials
    Given the user navigates to the registration page of the application
    When the user enters the following details:
      | FirstName       | Venkat        |
      | LastName        | Reddy12       |
      | Email           | random        |
      | Telephone       | 9876544444    |
      | Password        | random        |
      | ConfirmPassword | random        |
    And the user selects the newsletter option "Yes"
    And the user accepts the privacy policy
    And the user clicks on the continue button
    Then the user account should be created successfully

  Scenario: user creates an account with invalid email
    Given the user navigates to the registration page of the application
    When the user enters the following details:
      | FirstName       | TestInvalid   |
      | LastName        | User          |
      | Email           | invalid-email |
      | Telephone       | 9876544444    |
      | Password        | Password@1    |
      | ConfirmPassword | Password@1    |
    And the user selects the newsletter option "No"
    And the user accepts the privacy policy
    And the user clicks on the continue button
    Then the user should see an error message
