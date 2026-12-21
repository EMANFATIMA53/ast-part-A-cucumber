package shop.steps;

import shop.Cart;

/**
 * Shared state injected into every step class by cucumber-picocontainer (Task 2G).
 *
 * One instance is created per scenario, so step classes that both declare a
 * World constructor parameter receive the SAME cart and the SAME caught exception.
 * This is how we share state between the "action" steps and the "assertion" steps
 * without using static fields.
 *
 * Author: Eman Fatima Nisar | SP23-BSE-053
 */
public class World {

    /** The cart under test for the current scenario. */
    public Cart cart;

    /** The last exception thrown by a cart action (null if the last action succeeded). */
    public RuntimeException caughtException;

    /** Replace the cart with a brand-new empty one and clear any caught error. */
    public void reset() {
        this.cart = new Cart();
        this.caughtException = null;
    }
}
