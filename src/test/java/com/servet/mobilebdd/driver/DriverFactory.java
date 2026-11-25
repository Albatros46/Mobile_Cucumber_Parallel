package com.servet.mobilebdd.driver;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import com.servet.mobilebdd.device.DeviceSlot;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

public final class DriverFactory {

    public static final String APP_PACKAGE = "com.saucelabs.mydemoapp.android";
    private static final Duration NEW_COMMAND_TIMEOUT = Duration.ofSeconds(120);
    private static final String DOWNLOAD_HINT = "run scripts/download-apps.ps1 (Windows) or scripts/download-apps.sh";

    private DriverFactory() {
    }

    public static AndroidDriver create(DeviceSlot slot) {
        return new AndroidDriver(serverUrl(), options(slot));
    }

    static UiAutomator2Options options(DeviceSlot slot) {
        Path app = Path.of(System.getProperty("app", "apps/mda-2.3.0-27.apk")).toAbsolutePath();
        if (!Files.exists(app)) {
            throw new IllegalStateException(app + " is missing: " + DOWNLOAD_HINT);
        }
        return new UiAutomator2Options()
                .setUdid(slot.udid())
                // each parallel session needs its own UiAutomator2 server port on the host
                .setSystemPort(slot.systemPort())
                .setApp(app.toString())
                .setAppPackage(APP_PACKAGE)
                .setAppActivity(".view.activities.SplashActivity")
                .setAppWaitActivity("*.MainActivity")
                .setNoReset(false)
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(NEW_COMMAND_TIMEOUT)
                .setUiautomator2ServerInstallTimeout(Duration.ofMinutes(3))
                .setAdbExecTimeout(Duration.ofMinutes(1));
    }

    private static URL serverUrl() {
        String url = System.getProperty("appium.url", "http://127.0.0.1:4723");
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException("appium.url is not a URL: " + url, e);
        }
    }
}
