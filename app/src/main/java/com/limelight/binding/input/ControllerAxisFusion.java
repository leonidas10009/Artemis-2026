package com.limelight.binding.input;

/**
 * Pure helpers for merging controller values coming from multiple Android input devices.
 *
 * <p>Android reports controller axes as signed values and triggers as unsigned bytes
 * (0..255) carried in a Java {@code byte}. The two cases need different comparisons:
 * sticks use the signed magnitude, while triggers must be compared as unsigned
 * values. Bitwise OR must never be used for these values; it combines bits and
 * produces values that are larger than (and unrelated to) both inputs.</p>
 */
final class ControllerAxisFusion {
    private ControllerAxisFusion() {
    }

    /**
     * Returns the signed value with the greatest magnitude. Ties keep the current
     * value, which makes the result deterministic when two devices report opposite
     * values with the same magnitude.
     */
    static short mergeAxis(short current, short candidate) {
        return Math.abs((int) candidate) > Math.abs((int) current) ? candidate : current;
    }

    /**
     * Returns the trigger value with the greatest unsigned magnitude. Triggers are
     * stored as 0..255 in a signed byte, so {@code 0xFF} must be treated as 255,
     * not as -1.
     */
    static byte mergeTrigger(byte current, byte candidate) {
        return (candidate & 0xFF) > (current & 0xFF) ? candidate : current;
    }
}
