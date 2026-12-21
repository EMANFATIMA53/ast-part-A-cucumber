package shop;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shopping Cart - System Under Test.
 *
 * Author: Eman Fatima Nisar | SP23-BSE-053 | BSE-8
 * Automated Software Testing (CSE482) - Part A, Task 1D.
 *
 * Business rules (from the lab sheet):
 *   Catalogue : Pen $2, Notebook $5, Backpack $40, Headphones $60. Max 10 of any one item.
 *   Adding    : Quantity >= 1. Re-adding an item increases its quantity. Over 10 is an error.
 *   Discounts : SAVE10 = 10% off any subtotal. SAVE20 = 20% off when subtotal >= $100.
 *               Any other code is "Invalid code".
 *   Shipping  : $5, but free when the discounted subtotal is >= $50.
 *
 * All money is handled in whole cents (int) internally to avoid floating-point rounding.
 * Business logic lives here, NOT in the step classes.
 */
public class Cart {

    private static final int MAX_PER_ITEM = 10;
    private static final int SHIPPING_CENTS = 500;        // $5.00
    private static final int FREE_SHIPPING_THRESHOLD = 5000; // $50.00
    private static final int SAVE20_MIN_SUBTOTAL = 10000;    // $100.00

    /** Catalogue: item name -> unit price in cents. */
    private static final Map<String, Integer> CATALOGUE = Map.of(
            "Pen", 200,
            "Notebook", 500,
            "Backpack", 4000,
            "Headphones", 6000
    );

    /** Cart lines: item name -> quantity. LinkedHashMap keeps insertion order for readable output. */
    private final Map<String, Integer> items = new LinkedHashMap<>();

    /** The currently applied discount code, or null if none. */
    private String appliedCode = null;

    /**
     * Add quantity of an item to the cart.
     * Re-adding an existing item increases its quantity.
     *
     * @throws IllegalArgumentException if the item is unknown, quantity < 1,
     *                                  or the resulting quantity exceeds 10.
     */
    public void add(String item, int quantity) {
        if (!CATALOGUE.containsKey(item)) {
            throw new IllegalArgumentException("Unknown item: " + item);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        int current = items.getOrDefault(item, 0);
        int updated = current + quantity;
        if (updated > MAX_PER_ITEM) {
            throw new IllegalArgumentException("Cannot have more than 10 of any one item");
        }
        items.put(item, updated);
    }

    /**
     * Remove an item from the cart completely.
     *
     * @throws IllegalArgumentException if the item is not in the cart.
     */
    public void remove(String item) {
        if (!items.containsKey(item)) {
            throw new IllegalArgumentException("Item not in cart: " + item);
        }
        items.remove(item);
    }

    /**
     * Apply a discount code.
     *
     * @throws IllegalArgumentException with message "Invalid code" for any unknown code.
     */
    public void applyCode(String code) {
        if (!"SAVE10".equals(code) && !"SAVE20".equals(code)) {
            throw new IllegalArgumentException("Invalid code");
        }
        this.appliedCode = code;
    }

    /** @return the raw subtotal in cents, before any discount or shipping. */
    public int subtotalCents() {
        int total = 0;
        for (Map.Entry<String, Integer> line : items.entrySet()) {
            total += CATALOGUE.get(line.getKey()) * line.getValue();
        }
        return total;
    }

    /** @return the subtotal after the discount code is applied (shipping not yet added). */
    public int discountedSubtotalCents() {
        int subtotal = subtotalCents();
        if ("SAVE10".equals(appliedCode)) {
            return subtotal - (subtotal * 10 / 100);
        }
        if ("SAVE20".equals(appliedCode) && subtotal >= SAVE20_MIN_SUBTOTAL) {
            return subtotal - (subtotal * 20 / 100);
        }
        // SAVE20 below the $100 threshold has no effect.
        return subtotal;
    }

    /** @return shipping charge in cents: $5, or $0 when discounted subtotal >= $50. An empty cart is never charged shipping. */
    public int shippingCents() {
        if (items.isEmpty()) {
            return 0;
        }
        return discountedSubtotalCents() >= FREE_SHIPPING_THRESHOLD ? 0 : SHIPPING_CENTS;
    }

    /** @return the final total in cents: discounted subtotal + shipping. */
    public int totalCents() {
        return discountedSubtotalCents() + shippingCents();
    }

    /** @return quantity of a given item currently in the cart (0 if absent). */
    public int quantityOf(String item) {
        return items.getOrDefault(item, 0);
    }

    /** @return true if the item is currently in the cart. */
    public boolean contains(String item) {
        return items.containsKey(item);
    }

    /** @return number of distinct line items in the cart. */
    public int lineCount() {
        return items.size();
    }

    // ---- Convenience helpers in dollars, handy for readable steps/assertions ----

    public double subtotal()            { return subtotalCents() / 100.0; }
    public double discountedSubtotal()  { return discountedSubtotalCents() / 100.0; }
    public double shipping()            { return shippingCents() / 100.0; }
    public double total()               { return totalCents() / 100.0; }
}
