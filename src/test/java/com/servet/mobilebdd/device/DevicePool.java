package com.servet.mobilebdd.device;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/** A fixed set of devices that scenarios borrow one at a time; a borrowed device is never handed out twice. */
public final class DevicePool {

    public static final int BASE_SYSTEM_PORT = 8200;
    private static final int DEFAULT_TIMEOUT_SECONDS = 600;

    private static DevicePool shared;

    private final List<DeviceSlot> slots;
    private final BlockingQueue<DeviceSlot> free;
    private final Map<DeviceSlot, Thread> holders = new ConcurrentHashMap<>();
    private final Duration timeout;

    public DevicePool(List<DeviceSlot> slots, Duration timeout) {
        if (slots.isEmpty()) {
            throw new IllegalArgumentException("A device pool needs at least one device");
        }
        Set<String> udids = new HashSet<>();
        Set<Integer> ports = new HashSet<>();
        for (DeviceSlot slot : slots) {
            if (!udids.add(slot.udid())) {
                throw new IllegalArgumentException("Duplicate udid: " + slot.udid());
            }
            if (!ports.add(slot.systemPort())) {
                throw new IllegalArgumentException("Duplicate systemPort: " + slot.systemPort());
            }
        }
        this.slots = List.copyOf(slots);
        this.free = new ArrayBlockingQueue<>(slots.size(), true, slots);
        this.timeout = timeout;
    }

    /** Slot i gets systemPort 8200 + i. */
    public static List<DeviceSlot> slotsFor(List<String> udids) {
        List<DeviceSlot> result = new ArrayList<>();
        for (int i = 0; i < udids.size(); i++) {
            result.add(new DeviceSlot(udids.get(i), BASE_SYSTEM_PORT + i));
        }
        return result;
    }

    /** The pool of this JVM, built once from -Ddevices or adb. */
    public static synchronized DevicePool shared() {
        if (shared == null) {
            List<String> udids;
            try {
                udids = DeviceDiscovery.udids();
            } catch (IOException e) {
                throw new IllegalStateException("Could not list devices: " + e.getMessage(), e);
            }
            if (udids.isEmpty()) {
                throw new IllegalStateException(
                        "No device found: start an emulator or pass -Ddevices=udid1,udid2 (see adb devices)");
            }
            int seconds = Integer.getInteger("device.borrow.timeout.seconds", DEFAULT_TIMEOUT_SECONDS);
            shared = new DevicePool(slotsFor(udids), Duration.ofSeconds(seconds));
        }
        return shared;
    }

    /** Blocks until a device is free; fails with a clear message when none frees up in time. */
    public DeviceSlot borrow() {
        try {
            DeviceSlot slot = free.poll(timeout.toMillis(), TimeUnit.MILLISECONDS);
            if (slot == null) {
                throw new IllegalStateException("No free device after " + timeout.toSeconds() + "s; all "
                        + slots.size() + " device(s) are busy: " + udids()
                        + ". Add devices or raise -Ddevice.borrow.timeout.seconds");
            }
            holders.put(slot, Thread.currentThread());
            return slot;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for a free device", e);
        }
    }

    /** Only the thread that borrowed the slot may return it. */
    public void release(DeviceSlot slot) {
        if (!holders.remove(slot, Thread.currentThread())) {
            throw new IllegalStateException(slot.udid() + " is not held by thread " + Thread.currentThread().getName());
        }
        free.add(slot);
    }

    public int size() {
        return slots.size();
    }

    public int available() {
        return free.size();
    }

    private List<String> udids() {
        return slots.stream().map(DeviceSlot::udid).toList();
    }
}
