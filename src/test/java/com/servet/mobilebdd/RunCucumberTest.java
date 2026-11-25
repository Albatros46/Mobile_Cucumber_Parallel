package com.servet.mobilebdd;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Entry point for mvn test: runs every .feature under src/test/resources/features.
 * failIfNoTests is off so that -Dgroups=unit, which filters every scenario out, does not fail the suite.
 */
@Suite(failIfNoTests = false)
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
class RunCucumberTest {
}
