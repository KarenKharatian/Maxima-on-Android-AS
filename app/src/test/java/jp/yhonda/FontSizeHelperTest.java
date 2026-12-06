package jp.yhonda;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FontSizeHelperTest {
    @Test
    public void parseAndClampHandlesDefaultsAndInvalidStrings() {
        assertEquals(20, FontSizeHelper.getInputSizeSp(null));
        assertEquals(20, FontSizeHelper.getInputSizeSp(""));
        assertEquals(20, FontSizeHelper.getInputSizeSp("not-a-number"));
        assertEquals(20, FontSizeHelper.getOutputSizePx(null));
        assertEquals(20, FontSizeHelper.getOutputSizePx("abc"));
    }

    @Test
    public void parseAndClampBoundsLegacyValues() {
        // Legacy options were 10, 20, 30, 40; out-of-range values clamp cleanly.
        assertEquals(12, FontSizeHelper.getInputSizeSp("10"));
        assertEquals(20, FontSizeHelper.getInputSizeSp("20"));
        assertEquals(30, FontSizeHelper.getInputSizeSp("30"));
        assertEquals(32, FontSizeHelper.getInputSizeSp("40"));

        assertEquals(12, FontSizeHelper.getOutputSizePx("10"));
        assertEquals(20, FontSizeHelper.getOutputSizePx("20"));
        assertEquals(30, FontSizeHelper.getOutputSizePx("30"));
        assertEquals(36, FontSizeHelper.getOutputSizePx("40"));
    }

    @Test
    public void clampAndSnapRoundsToNearestStep() {
        assertEquals(18, FontSizeHelper.getInputSizeSp("18"));
        assertEquals(20, FontSizeHelper.getInputSizeSp("19"));
        assertEquals(24, FontSizeHelper.getOutputSizePx("23"));
    }

    @Test
    public void progressAndSizeRoundTrip() {
        int maxInputProgress = FontSizeHelper.maxProgress(
                FontSizeHelper.MIN_INPUT_SIZE,
                FontSizeHelper.MAX_INPUT_SIZE,
                FontSizeHelper.STEP_INPUT_SIZE);
        assertEquals(10, maxInputProgress);

        for (int p = 0; p <= maxInputProgress; p++) {
            int size = FontSizeHelper.progressToSize(
                    p,
                    FontSizeHelper.MIN_INPUT_SIZE,
                    FontSizeHelper.MAX_INPUT_SIZE,
                    FontSizeHelper.STEP_INPUT_SIZE);
            assertEquals(p, FontSizeHelper.sizeToProgress(
                    size,
                    FontSizeHelper.MIN_INPUT_SIZE,
                    FontSizeHelper.MAX_INPUT_SIZE,
                    FontSizeHelper.STEP_INPUT_SIZE));
        }
    }

    @Test
    public void sizeTierMapsExpectedLabels() {
        assertEquals(FontSizeHelper.TIER_SMALL,
                FontSizeHelper.sizeTier(12, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_SMALL,
                FontSizeHelper.sizeTier(14, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_MEDIUM,
                FontSizeHelper.sizeTier(20, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_LARGE,
                FontSizeHelper.sizeTier(26, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE,
                FontSizeHelper.sizeTier(32, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));

        assertEquals(FontSizeHelper.TIER_SMALL,
                FontSizeHelper.sizeTier(12, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_MEDIUM,
                FontSizeHelper.sizeTier(20, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_LARGE,
                FontSizeHelper.sizeTier(26, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE,
                FontSizeHelper.sizeTier(36, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
    }
}
