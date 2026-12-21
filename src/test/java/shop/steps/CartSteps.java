package shop.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Step definitions (Task 1C, 2B, 2C, 2G).
 *
 * - State is held in the injected {@link World} (picocontainer), never in statics.
 * - Business logic stays in {@link shop.Cart}; these steps only drive it and assert.
 * - Cucumber Expressions used: {int}, {string}, {double} and the custom {money}.
 * - "try to ..." steps catch the thrown exception into the World for later assertion.
 *
 * Author: Eman Fatima Nisar | SP23-BSE-053
 */
public class CartSteps {

    private final World world;

    // picocontainer injects the shared World instance for this scenario.
    public CartSteps(World world) {
        this.world = world;
    }

    // ----- Setup -------------------------------------------------------------

    @Given("an empty cart")
    public void an_empty_cart() {
        if (world.cart == null) {
            world.reset();
        }
        assertEquals(0, world.cart.lineCount(), "cart should start empty");
    }

    // ----- Adding (reused as both Given and When across many scenarios) ------

    // One annotation is enough: Cucumber matches a step by its text, not its
    // keyword, so "Given I add ..." in the feature still matches this @When.
    @When("I add {int} {string} to the cart")
    public void i_add_items(int quantity, String item) {
        world.cart.add(item, quantity);
    }

    @When("the customer adds these items:")
    public void the_customer_adds_these_items(DataTable table) {
        // Task 2B: read the table with asMaps(), one row per item.
        List<Map<String, String>> rows = table.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            String item = row.get("item");
            int qty = Integer.parseInt(row.get("quantity"));
            world.cart.add(item, qty);
        }
    }

    // ----- Removing ----------------------------------------------------------

    @When("I remove {string} from the cart")
    public void i_remove_from_the_cart(String item) {
        world.cart.remove(item);
    }

    // ----- Discount codes ----------------------------------------------------

    @When("I apply the discount code {string}")
    public void i_apply_the_discount_code(String code) {
        world.cart.applyCode(code);
    }

    // ----- Negative actions: catch the error into the World (Task 2G) --------

    @When("I try to add {int} {string} to the cart")
    public void i_try_to_add(int quantity, String item) {
        try {
            world.cart.add(item, quantity);
        } catch (RuntimeException ex) {
            world.caughtException = ex;
        }
    }

    @When("I try to apply the discount code {string}")
    public void i_try_to_apply_code(String code) {
        try {
            world.cart.applyCode(code);
        } catch (RuntimeException ex) {
            world.caughtException = ex;
        }
    }

    // ----- Assertions --------------------------------------------------------

    @Then("the cart contains {int} {string}")
    public void the_cart_contains(int quantity, String item) {
        assertEquals(quantity, world.cart.quantityOf(item),
                "quantity of " + item);
    }

    @Then("the cart does not contain {string}")
    public void the_cart_does_not_contain(String item) {
        assertFalse(world.cart.contains(item),
                item + " should not be in the cart");
    }

    @Then("the cart has {int} line items")
    public void the_cart_has_line_items(int count) {
        assertEquals(count, world.cart.lineCount(), "number of line items");
    }

    // {money} custom parameter type -> value in cents
    @Then("the subtotal is {money}")
    public void the_subtotal_is(int cents) {
        assertEquals(cents, world.cart.subtotalCents(), "subtotal (cents)");
    }

    @Then("the discounted subtotal is {money}")
    public void the_discounted_subtotal_is(int cents) {
        assertEquals(cents, world.cart.discountedSubtotalCents(), "discounted subtotal (cents)");
    }

    @Then("the shipping is {money}")
    public void the_shipping_is(int cents) {
        assertEquals(cents, world.cart.shippingCents(), "shipping (cents)");
    }

    @Then("the total is {money}")
    public void the_total_is(int cents) {
        assertEquals(cents, world.cart.totalCents(), "total (cents)");
    }

    // {double} expression usage
    @Then("the total in dollars is {double}")
    public void the_total_in_dollars_is(double dollars) {
        assertEquals(dollars, world.cart.total(), 0.001, "total (dollars)");
    }

    // {string} expression usage for the expected error message
    @Then("the action is rejected with message {string}")
    public void the_action_is_rejected_with_message(String expectedMessage) {
        assertNotNull(world.caughtException, "an exception should have been thrown");
        assertEquals(expectedMessage, world.caughtException.getMessage(), "error message");
    }
}
