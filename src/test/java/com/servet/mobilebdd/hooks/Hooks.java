package com.servet.mobilebdd.hooks;

import java.nio.charset.StandardCharsets;

import org.openqa.selenium.OutputType;

import com.servet.mobilebdd.device.DevicePool;
import com.servet.mobilebdd.device.DeviceSlot;
import com.servet.mobilebdd.driver.DriverFactory;
import com.servet.mobilebdd.driver.World;

import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

    private final World world;

    public Hooks(World world) {
        this.world = world;
    }

    @Before
    public void startSession(Scenario scenario) {
        DevicePool pool = DevicePool.shared();
        DeviceSlot slot = pool.borrow();
        try {
            world.start(slot, DriverFactory.create(slot));
        } catch (RuntimeException e) {
            // no session means @After has nothing to quit, but the device must go back
            pool.release(slot);
            throw e;
        }
        scenario.log("device=" + slot.udid() + " systemPort=" + slot.systemPort());
    }

    @After
    public void endSession(Scenario scenario) {
        if (!world.hasDriver()) {
            return;
        }
        DeviceSlot slot = world.slot();
        try {
            if (scenario.isFailed()) {
                attachEvidence(scenario);
            }
        } finally {
            try {
                world.quit();
            } finally {
                DevicePool.shared().release(slot);
            }
        }
    }

    private void attachEvidence(Scenario scenario) {
        try {
            AndroidDriver driver = world.driver();
            scenario.attach(driver.getScreenshotAs(OutputType.BYTES), "image/png", "screenshot");
            // the page source shows which locator to fix
            scenario.attach(driver.getPageSource().getBytes(StandardCharsets.UTF_8), "text/xml", "page source");
        } catch (RuntimeException e) {
            // evidence must never hide the failure that is being reported
            scenario.log("Could not capture evidence: " + e.getMessage());
        }
    }
}
