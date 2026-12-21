@regression
Feature: Shopping Cart
  As an online shopper
  I want to add, remove and price items in my cart
  So that I pay the correct total including discounts and shipping

  # A fresh, empty cart is created before every scenario (Task 2D @Before + Task 2A Background).
  Background:
    Given an empty cart

  # ---------------------------------------------------------------------------
  # Task 1B - positive / core scenarios (one behaviour each)
  # ---------------------------------------------------------------------------

  @smoke
  Scenario: Add one item to the cart
    When I add 1 "Pen" to the cart
    Then the cart contains 1 "Pen"
    And the subtotal is $2.00

  @smoke
  Scenario: Adding the same item twice increases its quantity
    When I add 1 "Pen" to the cart
    And I add 1 "Pen" to the cart
    Then the cart contains 2 "Pen"
    And the subtotal is $4.00

  Scenario: Remove an item from the cart
    Given I add 1 "Notebook" to the cart
    And I add 1 "Backpack" to the cart
    When I remove "Notebook" from the cart
    Then the cart does not contain "Notebook"
    And the subtotal is $40.00

  Scenario: An empty cart has a total of $0
    Then the subtotal is $0.00
    And the total is $0.00

  Scenario: Subtotal of mixed items is summed correctly
    When I add 2 "Pen" to the cart
    And I add 1 "Notebook" to the cart
    And I add 1 "Backpack" to the cart
    Then the subtotal is $49.00

  @smoke
  Scenario: Shipping is charged on a small order
    When I add 1 "Backpack" to the cart
    And I add 1 "Notebook" to the cart
    Then the shipping is $5.00
    And the total is $50.00
    And the total in dollars is 50.0

  Scenario: Shipping is free when the discounted subtotal reaches $50
    When I add 1 "Headphones" to the cart
    Then the shipping is $0.00
    And the total is $60.00

  # ---------------------------------------------------------------------------
  # Task 1E - negative scenarios (something is refused or absent)
  # ---------------------------------------------------------------------------

  @negative
  Scenario: Adding a quantity of zero is refused
    When I try to add 0 "Pen" to the cart
    Then the action is rejected with message "Quantity must be at least 1"

  @negative
  Scenario: Adding an eleventh unit of an item is refused
    Given I add 10 "Pen" to the cart
    When I try to add 1 "Pen" to the cart
    Then the action is rejected with message "Cannot have more than 10 of any one item"

  @negative
  Scenario: A removed item must not remain in the cart
    Given I add 1 "Headphones" to the cart
    When I remove "Headphones" from the cart
    Then the cart does not contain "Headphones"

  # ---------------------------------------------------------------------------
  # Task 2A - Scenario Outline: discount codes and the $50 shipping boundary
  # ---------------------------------------------------------------------------

  # Covers: SAVE10, SAVE20 below the $100 threshold (no effect), SAVE20 at/above
  # $100 (applies), and the $50 free-shipping boundary (charged vs free).
  # Note: the catalogue (max $60 item, max 10 each) cannot form an exact $99/$100
  # subtotal from one item type, so the SAVE20 threshold is exercised just-below
  # ($80) and above ($120). Invalid codes throw, so they are tested separately below.
  @regression
  Scenario Outline: Discount codes and shipping boundaries
    When I add <qty> "<item>" to the cart
    And I apply the discount code "<code>"
    Then the discounted subtotal is <discounted>
    And the shipping is <shipping>

    Examples:
      | item       | qty | code   | discounted | shipping |
      | Headphones | 1   | SAVE10 | $54.00     | $0.00    |
      | Notebook   | 1   | SAVE10 | $4.50      | $5.00    |
      | Backpack   | 2   | SAVE20 | $80.00     | $0.00    |
      | Backpack   | 3   | SAVE20 | $96.00     | $0.00    |
      | Backpack   | 1   | SAVE10 | $36.00     | $5.00    |
      | Notebook   | 10  | SAVE10 | $45.00     | $5.00    |

  # ---------------------------------------------------------------------------
  # Task 2B - Data Table + Task 2C custom {money} parameter type
  # ---------------------------------------------------------------------------

  @regression
  Scenario: Adding several items from a data table
    When the customer adds these items:
      | item       | quantity |
      | Pen        | 3        |
      | Notebook   | 2        |
      | Headphones | 1        |
    Then the cart has 3 line items
    And the subtotal is $76.00

  # ---------------------------------------------------------------------------
  # Task 2G - expected errors via the shared World (all three error rules)
  # ---------------------------------------------------------------------------

  @negative
  Scenario: Invalid discount code raises a clear error
    Given I add 1 "Pen" to the cart
    When I try to apply the discount code "HALFOFF"
    Then the action is rejected with message "Invalid code"
