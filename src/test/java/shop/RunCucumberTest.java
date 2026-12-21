package shop;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

/**
 * Cucumber runner on the JUnit Platform (Task 1A).
 *
 * @Suite                       - makes this a JUnit Platform suite
 * @IncludeEngines("cucumber")  - run the Cucumber engine
 * @SelectClasspathResource     - where the .feature files live
 * GLUE                         - package that holds step definitions + hooks
 *
 * Author: Eman Fatima Nisar | SP23-BSE-053
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "shop.steps")
public class RunCucumberTest {
}
