# Part A — Shopping Cart BDD with Cucumber

**Author:** Eman Fatima Nisar — SP23-BSE-053 — BSE, 8th Semester
**Course:** Automated Software Testing (CSE482)
**Stack:** Java 17+, Maven, Cucumber 7, JUnit 5 (JUnit Platform)

A behaviour-driven test suite for a `shop.Cart` class. Specifications are written
in Gherkin; Cucumber binds them to Java step definitions that drive the cart and
assert its behaviour.

## Project layout

```
shopping-cart-bdd/
├── pom.xml
├── README.md
└── src
    ├── main/java/shop/Cart.java                 # System Under Test (business logic)
    └── test
        ├── java/shop/
        │   ├── RunCucumberTest.java             # @Suite runner (Task 1A)
        │   └── steps/
        │       ├── CartSteps.java               # @Given/@When/@Then (Task 1C, 2B, 2G)
        │       ├── Hooks.java                    # @Before/@After/@AfterStep (Task 2D)
        │       ├── ParameterTypes.java           # custom {money} type (Task 2C)
        │       └── World.java                    # shared state via picocontainer (Task 2G)
        └── resources/
            ├── features/cart.feature             # Gherkin scenarios (Task 1B, 1E, 2A)
            └── junit-platform.properties         # tags + HTML/JSON reports (Task 2E, 2F)
```

## Setup & run commands

```bash
# 1. Run the whole suite (downloads dependencies on first run)
mvn test

# 2. Run only one tag group (Task 2E)
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@regression"
mvn test -Dcucumber.filter.tags="@negative"

# 3. Run everything EXCEPT the negative scenarios (exclude a group)
mvn test -Dcucumber.filter.tags="not @negative"

# 4. Combine tags
mvn test -Dcucumber.filter.tags="@regression and not @negative"
```

## Reports (Task 2F)

After `mvn test`, open:

- HTML: `target/cucumber-report/cucumber.html`  ← committed to the repo
- JSON: `target/cucumber-report/cucumber.json`

## System Under Test — business rules

| Area      | Rule |
|-----------|------|
| Catalogue | Pen $2, Notebook $5, Backpack $40, Headphones $60. Max 10 of any one item. |
| Adding    | Quantity ≥ 1 ("Quantity must be at least 1"). Re-adding increases quantity. Over 10 errors. |
| Discounts | SAVE10 = 10% off any subtotal. SAVE20 = 20% off when subtotal ≥ $100. Else "Invalid code". |
| Shipping  | $5, free when the discounted subtotal ≥ $50. (An empty cart is never charged shipping.) |

## Where each task requirement lives

| Requirement | Location |
|-------------|----------|
| 1A Setup + runner | `pom.xml`, `RunCucumberTest.java` |
| 1B ≥6 scenarios, Given/When/Then/And/But | `cart.feature` (add one, add twice, remove, empty total $0, mixed subtotal, shipping charged/free) |
| 1C Step defs, Cucumber Expressions `{int}`/`{string}`/`{double}`, state in fields, ≥8 reused steps | `CartSteps.java` |
| 1D Implementation, logic out of steps | `Cart.java` |
| 1E 3 negative scenarios | `cart.feature` (@negative: qty 0, 11th unit, removed item absent) |
| 2A Background + Scenario Outline ≥6 rows | `cart.feature` |
| 2B DataTable `asMaps()` | `CartSteps.the_customer_adds_these_items` |
| 2C Custom `@ParameterType` `{money}` | `ParameterTypes.java` (used in 4 steps) |
| 2D @Before / @After / @AfterStep | `Hooks.java` |
| 2E Tags + command-line filtering + defaults | `@smoke/@regression/@negative`, `junit-platform.properties` |
| 2F HTML + JSON reports | `junit-platform.properties` `cucumber.plugin` |
| 2G picocontainer World, thrown + caught exception, exact message, all 3 error rules | `World.java`, `CartSteps` "try to ..." steps |

## Note on the SAVE20 examples

The catalogue (max item $60, max 10 each, single item type per outline row) cannot
form an exact $99/$100 subtotal, so the SAVE20 $100 threshold is exercised
just-below ($80 → no discount) and above ($120 → 20% off). Invalid discount codes
throw, so they are verified in a dedicated `@negative` scenario rather than inside
the pricing outline.

## Screenshots to capture for submission

1. `mvn test` output with **all scenarios passing** (the BUILD SUCCESS summary).
2. A tag run, e.g. `mvn test -Dcucumber.filter.tags="@smoke"`.
3. (Before writing steps) `mvn test` showing the **undefined-step snippets** — see
   the guide; delete `CartSteps.java` temporarily, run, screenshot, restore.
```
