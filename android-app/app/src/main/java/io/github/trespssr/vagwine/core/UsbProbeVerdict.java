package io.github.trespssr.vagwine.core;

/** A simulated HID registration cannot establish physical USB compatibility. */
public final class UsbProbeVerdict {
    private UsbProbeVerdict() {}

    public static boolean passes(boolean winebusOk,
                                 boolean ftdiDetected, boolean ftdiBridgeOk,
                                 boolean hidDetected, boolean hidBridgeOk) {
        return winebusOk
                && (ftdiDetected || hidDetected)
                && (!ftdiDetected || ftdiBridgeOk)
                && (!hidDetected || hidBridgeOk);
    }
}
