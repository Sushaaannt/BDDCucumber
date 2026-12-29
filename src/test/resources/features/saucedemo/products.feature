@products
Feature: Product catalogue and cart

  Background:
    Given the user is on the login page
    And the user logs in with username "standard_user" and password "secret_sauce"

  @smoke
  Scenario: Catalogue shows the expected products
    Then the following products are listed:
      | Sauce Labs Backpack     |
      | Sauce Labs Bike Light   |
      | Sauce Labs Bolt T-Shirt |

  @regression
  Scenario: Adding products updates the cart badge
    When the user adds "Sauce Labs Backpack" to the cart
    And the user adds "Sauce Labs Bike Light" to the cart
    Then the cart badge shows 2

  @regression
  Scenario: Sort products by price
    When the user sorts products by "Price (low to high)"
    Then the prices are in ascending order
