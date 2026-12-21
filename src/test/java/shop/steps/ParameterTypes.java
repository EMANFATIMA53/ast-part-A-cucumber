package shop.steps;

import io.cucumber.java.ParameterType;

/**
 * Custom Cucumber parameter type (Task 2C).
 *
 * {money} matches a string like "$12.50" or "$0.00" and converts it directly
 * into an int number of cents, so step methods receive a clean integer and the
 * feature file stays readable with real currency formatting.
 *
 * Used in at least two steps:  "the subtotal is {money}", "the total is {money}",
 * "the shipping is {money}", "the discounted subtotal is {money}".
 *
 * Author: Eman Fatima Nisar | SP23-BSE-053
 */
public class ParameterTypes {

    /**
     * Matches currency such as $2, $5.00, $54.00.
     * Capture group 1 = dollars, optional group 2 = cents.
     * Returns the value in whole cents.
     */
    @ParameterType("\\$(\\d+)(?:\\.(\\d{2}))?")
    public Integer money(String dollars, String cents) {
        int d = Integer.parseInt(dollars);
        int c = (cents == null) ? 0 : Integer.parseInt(cents);
        return d * 100 + c;
    }
}
