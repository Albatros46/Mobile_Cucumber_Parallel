package com.servet.mobilebdd.device;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/** Where the device list comes from: -Ddevices=udid1,udid2 wins, otherwise adb. */
public final class DeviceDiscovery {

    private DeviceDiscovery() {
    }

    public static List<String> udids() throws IOException {
        String configured = System.getProperty("devices");
        if (configured != null && !configured.isBlank()) {
            return Arrays.stream(configured.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        }
        return AdbDevices.list();
    }
}
