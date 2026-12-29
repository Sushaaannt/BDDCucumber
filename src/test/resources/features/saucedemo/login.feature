@login
Feature: Login to Swag Labs
  As a shopper
  I want to log in
  So that I can buy products

  # Background runs before EVERY scenario in this file
  Background:
    Given the user is on the login page

  @smoke
  Scenario: Successful login with a valid user
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the page title should be "Products"

  # Scenario Outline = same steps, run once per row of Examples
  @regression
  Scenario Outline: Login is rejected for bad credentials
    When the user logs in with username "<username>" and password "<password>"
    Then the error message "<message>" is shown

    Examples:
      | username        | password     | message                                                                   |
      | locked_out_user | secret_sauce | Epic sadface: Sorry, this user has been locked out.                       |
      | standard_user   | wrong_pass   | Epic sadface: Username and password do not match any user in this service |
      |                 | secret_sauce | Epic sadface: Username is required                                        |
