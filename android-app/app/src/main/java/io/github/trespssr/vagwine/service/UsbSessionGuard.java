package io.github.trespssr.vagwine.service;

import java.util.HashSet;
import java.util.Set;

/** Tracks the exact USB connections established at launch, not merely VID/PID. */
public final class UsbSessionGuard {
    private final Set<String> selected;
    private volatile boolean lost;

    public UsbSessionGuard(Set<String> selected) {
        this.selected = new HashSet<>(selected);
    }

    public boolean isLost() {
        return lost;
    }

    /** Returns true only on the first observation of a selected connection being lost. */
    public synchronized boolean observe(Set<String> present, String detachedDeviceName) {
        if (lost || selected.isEmpty()) return false;
        if ((detachedDeviceName != null && selected.contains(detachedDeviceName))
                || !present.containsAll(selected)) {
            lost = true;
            return true;
        }
        return false;
    }
}
