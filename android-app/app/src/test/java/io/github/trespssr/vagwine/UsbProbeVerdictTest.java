package io.github.trespssr.vagwine;
import io.github.trespssr.vagwine.core.UsbProbeVerdict;
import org.junit.Test;
import static org.junit.Assert.*;

public class UsbProbeVerdictTest {
    @Test public void loopbackAloneIsNotPhysicalSuccess() {
        assertFalse(UsbProbeVerdict.passes(true, false, false, false, false));
    }
    @Test public void failedFtdiCannotPassWithSuccessfulLoopback() {
        assertFalse(UsbProbeVerdict.passes(true, true, false, false, false));
    }
    @Test public void successfulPhysicalFtdiAndWinebusPass() {
        assertTrue(UsbProbeVerdict.passes(true, true, true, false, false));
    }
    @Test public void hidWithoutPermissionCannotPass() {
        assertFalse(UsbProbeVerdict.passes(true, false, false, true, false));
    }
    @Test public void successfulHidAndWinebusPass() {
        assertTrue(UsbProbeVerdict.passes(true, false, false, true, true));
    }
    @Test public void failureOfEitherDetectedTypeFails() {
        assertFalse(UsbProbeVerdict.passes(true, true, true, true, false));
        assertFalse(UsbProbeVerdict.passes(true, true, false, true, true));
        assertTrue(UsbProbeVerdict.passes(true, true, true, true, true));
    }
    @Test public void winebusFailureAlwaysFails() {
        assertFalse(UsbProbeVerdict.passes(false, true, true, true, true));
    }
}
