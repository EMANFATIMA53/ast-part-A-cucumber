package shop.steps;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

/**
 * Lifecycle hooks (Task 2D).
 *
 * The World is injected (picocontainer), so these hooks act on the very same
 * cart the step classes use.
 *
 *  @Before     - create a fresh, empty cart before each scenario.
 *  @After      - clean up after each scenario.
 *  @AfterStep  - if the scenario has failed, attach a diagnostic message using
 *                the Scenario object.
 *
 * Author: Eman Fatima Nisar | SP23-BSE-053
 */
public class Hooks {

    private final World world;

    public Hooks(World world) {
        this.world = world;
    }

    @Before
    public void setUp(Scenario scenario) {
        world.reset();
        System.out.println("[BEFORE] Fresh cart created for: " + scenario.getName());
    }

    @AfterStep
    public void afterEachStep(Scenario scenario) {
        if (scenario.isFailed()) {
            String note = "Step failed in scenario '" + scenario.getName()
                    + "'. Last caught exception: "
                    + (world.caughtException == null ? "none" : world.caughtException.getMessage());
            scenario.log(note);          // attaches the note to the HTML/JSON report
            System.out.println("[AFTERSTEP] " + note);
        }
    }

    @After
    public void tearDown(Scenario scenario) {
        world.cart = null;               // clean up
        System.out.println("[AFTER] " + scenario.getName() + " -> " + scenario.getStatus());
    }
}
