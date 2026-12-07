package jp.yhonda;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FontSizeHelperTest {
    @Test
    public void parseAndClampHandlesDefaultsAndInvalidStrings() {
        assertEquals(FontSizeHelper.DEFAULT_INPUT_SIZE, FontSizeHelper.getInputSizeSp(null));
        assertEquals(FontSizeHelper.DEFAULT_INPUT_SIZE, FontSizeHelper.getInputSizeSp(""));
        assertEquals(FontSizeHelper.DEFAULT_INPUT_SIZE, FontSizeHelper.getInputSizeSp("not-a-number"));
        assertEquals(FontSizeHelper.DEFAULT_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx(null));
        assertEquals(FontSizeHelper.DEFAULT_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx(""));
        assertEquals(FontSizeHelper.DEFAULT_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("abc"));
    }

    @Test
    public void parseAndClampTrimsWhitespace() {
        assertEquals(24, FontSizeHelper.getInputSizeSp(" 24 "));
        assertEquals(FontSizeHelper.DEFAULT_INPUT_SIZE, FontSizeHelper.getInputSizeSp("   "));
    }

    @Test
    public void defaultsAreInsideRange() {
        assertEquals(FontSizeHelper.DEFAULT_INPUT_SIZE,
                FontSizeHelper.clamp(FontSizeHelper.DEFAULT_INPUT_SIZE,
                        FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.DEFAULT_OUTPUT_SIZE,
                FontSizeHelper.clamp(FontSizeHelper.DEFAULT_OUTPUT_SIZE,
                        FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
    }

    @Test
    public void parseAndClampBoundsOutOfRangeValues() {
        // Values below minimum clamp dynamically to MIN
        assertEquals(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.getInputSizeSp("0"));
        assertEquals(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("0"));

        // Values above maximum clamp dynamically to MAX
        assertEquals(FontSizeHelper.MAX_INPUT_SIZE, FontSizeHelper.getInputSizeSp("999"));
        assertEquals(FontSizeHelper.MAX_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("999"));
    }

    @Test
    public void parseAndClampKeepsInRangeValuesUnchanged() {
        assertEquals(18, FontSizeHelper.getInputSizeSp("18"));
        assertEquals(19, FontSizeHelper.getInputSizeSp("19"));
        assertEquals(23, FontSizeHelper.getOutputSizePx("23"));
    }

    @Test
    public void progressAndSizeRoundTrip() {
        assertRoundTrip(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE);
        assertRoundTrip(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE);
    }

    private static void assertRoundTrip(int min, int max) {
        int maxProgress = FontSizeHelper.maxProgress(min, max);
        for (int p = 0; p <= maxProgress; p++) {
            int size = FontSizeHelper.progressToSize(p, min, max);
            assertEquals(p, FontSizeHelper.sizeToProgress(size, min, max));
        }
    }

    @Test
    public void sizeTierMapsExpectedLabels() {
        assertEquals(FontSizeHelper.TIER_SMALL,
                FontSizeHelper.sizeTier(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE,
                FontSizeHelper.sizeTier(FontSizeHelper.MAX_INPUT_SIZE, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));

        assertEquals(FontSizeHelper.TIER_SMALL,
                FontSizeHelper.sizeTier(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE,
                FontSizeHelper.sizeTier(FontSizeHelper.MAX_OUTPUT_SIZE, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
    }

    @Test
    public void sizeTierCoversMiddleTiers() {
        // Input range 12..36: 22 -> ratio ~0.42 (Medium), 28 -> ratio ~0.67 (Large).
        assertEquals(FontSizeHelper.TIER_MEDIUM,
                FontSizeHelper.sizeTier(22, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_LARGE,
                FontSizeHelper.sizeTier(28, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
    }

    @Test
    public void defaultSizesAreMediumTier() {
        assertEquals(FontSizeHelper.TIER_MEDIUM,
                FontSizeHelper.sizeTier(FontSizeHelper.DEFAULT_INPUT_SIZE,
                        FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_MEDIUM,
                FontSizeHelper.sizeTier(FontSizeHelper.DEFAULT_OUTPUT_SIZE,
                        FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
    }

    @Test
    public void sizeTierWithDegenerateRangeIsMedium() {
        assertEquals(FontSizeHelper.TIER_MEDIUM, FontSizeHelper.sizeTier(20, 20, 20));
        assertEquals(FontSizeHelper.TIER_MEDIUM, FontSizeHelper.sizeTier(20, 30, 10));
    }

    @Test
    public void sizeTierClampsOutOfRangeSizes() {
        assertEquals(FontSizeHelper.TIER_SMALL,
                FontSizeHelper.sizeTier(-100, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE,
                FontSizeHelper.sizeTier(1000, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
    }
}