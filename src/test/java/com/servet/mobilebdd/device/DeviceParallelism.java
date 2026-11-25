package com.servet.mobilebdd.device;

import java.io.IOException;

import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;

/**
 * Ties Cucumber's thread count to the device count: runs before test discovery and sets the fixed
 * parallelism to the number of usable devices (1 when none are found). A value passed on the
 * command line (-Dcucumber.execution.parallel.config.fixed.parallelism=...) is left alone.
 */
public final class DeviceParallelism implements LauncherSessionListener {

    static final String PARALLELISM = "cucumber.execution.parallel.config.fixed.parallelism";
    static final String MAX_POOL_SIZE = "cucumber.execution.parallel.config.fixed.max-pool-size";

    @Override
    public void launcherSessionOpened(LauncherSession session) {
        if (System.getProperty(PARALLELISM) != null) {
            return;
        }
        String threads = String.valueOf(threadsFor(deviceCount()));
        System.setProperty(PARALLELISM, threads);
        System.setProperty(MAX_POOL_SIZE, threads);
    }

    static int threadsFor(int deviceCount) {
        return Math.max(1, deviceCount);
    }

    private static int deviceCount() {
        try {
            return DeviceDiscovery.udids().size();
        } catch (IOException | RuntimeException e) {
            // no adb or no device: one thread, the hooks report the real problem per scenario
            return 0;
        }
    }
}
