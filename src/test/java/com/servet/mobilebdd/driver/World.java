package com.servet.mobilebdd.driver;

import com.servet.mobilebdd.device.DeviceSlot;

import io.appium.java_client.android.AndroidDriver;

/** The device and Appium session of one scenario; PicoContainer creates one per scenario and injects it. */
public final class World {

    private DeviceSlot slot;
    private AndroidDriver driver;

    public void start(DeviceSlot slot, AndroidDriver driver) {
        this.slot = slot;
        this.driver = driver;
    }

    public boolean hasDriver() {
        return driver != null;
    }

    public AndroidDriver driver() {
        if (driver == null) {
            throw new IllegalStateException("No Appium session in this scenario");
        }
        return driver;
    }

    public DeviceSlot slot() {
        return slot;
    }

    public void quit() {
        AndroidDriver current = driver;
        driver = null;
        if (current != null) {
            current.quit();
        }
    }
}
