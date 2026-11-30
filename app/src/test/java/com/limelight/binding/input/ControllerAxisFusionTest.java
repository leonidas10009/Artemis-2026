package com.limelight.binding.input;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Regression tests for the multi-device controller fusion bug.
 *
 * <p>The old code merged axes with {@code |=}. With two contexts (for example a
 * controller split across Android input devices, or the on-screen controller plus a
 * physical controller), {@code 3000 | 3500} produced 4028 instead of 3500. These
 * tests lock in the corrected merge semantics.</p>
 */
public class ControllerAxisFusionTest {

    @Test
    public void singleContextAxisIsPassedThrough() {
        assertEquals(3000, ControllerAxisFusion.mergeAxis((short) 0, (short) 3000));
        assertEquals(-3000, ControllerAxisFusion.mergeAxis((short) 0, (short) -3000));
    }

    @Test
    public void axisMergeReturnsTheLargerMagnitudeWithoutBitwiseOr() {
        assertEquals(3500, ControllerAxisFusion.mergeAxis((short) 3000, (short) 3500));
        assertEquals(3000, ControllerAxisFusion.mergeAxis((short) 3000, (short) 2800));
        assertEquals(-3500, ControllerAxisFusion.mergeAxis((short) 3000, (short) -3500));
        assertEquals(-3000, ControllerAxisFusion.mergeAxis((short) -3000, (short) 2800));
    }

    @Test
    public void axisMergeHandlesShortMinValueWithoutOverflow() {
        assertEquals(Short.MIN_VALUE, ControllerAxisFusion.mergeAxis((short) 0, Short.MIN_VALUE));
        assertEquals(Short.MIN_VALUE, ControllerAxisFusion.mergeAxis(Short.MIN_VALUE, (short) 0));
    }

    @Test
    public void triggerMergeUsesUnsignedValues() {
        // 200 is stored as a negative Java byte; its unsigned value is 200, which
        // must win over 100. The old signed-abs comparison picked 100.
        assertEquals((byte) 200, ControllerAxisFusion.mergeTrigger((byte) 100, (byte) 200));
        assertEquals((byte) 200, ControllerAxisFusion.mergeTrigger((byte) 200, (byte) 100));
        assertEquals((byte) 255, ControllerAxisFusion.mergeTrigger((byte) 0, (byte) 255));
        assertEquals((byte) 255, ControllerAxisFusion.mergeTrigger((byte) 255, (byte) 0));
    }

    @Test
    public void triggerMergePassesSingleContextThrough() {
        assertEquals((byte) 0, ControllerAxisFusion.mergeTrigger((byte) 0, (byte) 0));
        assertEquals((byte) 128, ControllerAxisFusion.mergeTrigger((byte) 0, (byte) 128));
    }
}
