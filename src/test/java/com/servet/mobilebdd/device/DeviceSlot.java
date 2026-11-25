package com.servet.mobilebdd.device;

/** One device and the UiAutomator2 systemPort reserved for it, so parallel sessions never share a port. */
public record DeviceSlot(String udid, int systemPort) {

    public DeviceSlot {
        if (udid == null || udid.isBlank()) {
            throw new IllegalArgumentException("udid must not be blank");
        }
    }
}
