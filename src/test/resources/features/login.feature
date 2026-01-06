Feature: Login functionality

  Scenario: Successful login after registering valid credentials
    Given the user navigates to the registration page of the application
    When the user enters the following details:
      | FirstName       | Venkat        |
      | LastName        | Reddy         |
      | Email           | random        |
      | Telephone       | 9876544444    |
      | Password        | random        |
      | ConfirmPassword | random        |
    And the user selects the newsletter option "No"
    And the user accepts the privacy policy
    And the user clicks on the continue button
    Then the user account should be created successfully
    And user clicks logout
    Then user should be logged out

    # Now go to login and use the generated credentials
    When user first click on MyAccount
    And user click on login option
    When user enters email "random" and password "random"
    And user clicks Login button
    Then user should be logged in successfully

  Scenario: Login with invalid credentials
    Given user first click on MyAccount
    And user click on login option
    When user enters email "km@gmail.com" and password "wrongpass"
    And user clicks Login button
    Then user should see an error message

  Scenario: Login with blank email and password
    Given user first click on MyAccount
    And user click on login option
    When user enters email " " and password " "
    And user clicks Login button
    Then user should see an error message
