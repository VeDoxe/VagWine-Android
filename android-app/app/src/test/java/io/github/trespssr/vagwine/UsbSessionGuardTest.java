package io.github.trespssr.vagwine;

import io.github.trespssr.vagwine.service.UsbSessionGuard;
import java.util.Collections;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class UsbSessionGuardTest {
    private Set<String> devices(String... paths) {
        return new HashSet<>(Arrays.asList(paths));
    }

    @Test public void ignoresUnrelatedHotplug() {
        UsbSessionGuard guard = new UsbSessionGuard(devices("a"));
        assertFalse(guard.observe(devices("a","b"), null));
        assertFalse(guard.observe(devices("a"), "b"));
        assertFalse(guard.isLost());
    }

    @Test public void rejectsReplacementAndKeepsLossSticky() {
        UsbSessionGuard guard = new UsbSessionGuard(devices("a"));
        assertTrue(guard.observe(devices("b"), "a"));
        assertTrue(guard.isLost());
        assertFalse(guard.observe(devices("a","b"), null));
        assertTrue(guard.isLost());
    }

    @Test public void catchesRemovalEvenIfPathAlreadyReused() {
        UsbSessionGuard guard = new UsbSessionGuard(devices("a"));
        assertTrue(guard.observe(devices("a"), "a"));
    }

    @Test public void detectsMissingDeviceFromSnapshot() {
        UsbSessionGuard guard = new UsbSessionGuard(devices("a","b"));
        assertTrue(guard.observe(devices("a"), null));
    }

    @Test public void offlineSessionStaysOffline() {
        UsbSessionGuard guard = new UsbSessionGuard(Collections.emptySet());
        assertFalse(guard.observe(devices("a"), null));
        assertFalse(guard.isLost());
    }

    @Test public void snapshotsSelectedConnections() {
        Set<String> selected = devices("a");
        UsbSessionGuard guard = new UsbSessionGuard(selected);
        selected.clear();
        assertTrue(guard.observe(Collections.emptySet(), null));
    }
}
