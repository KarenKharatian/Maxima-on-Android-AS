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
    public void parseAndClampBoundsOutOfRangeValues() {
        // Values below minimum clamp dynamically to MIN
        assertEquals(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.getInputSizeSp("0"));
        assertEquals(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("0"));

        // Values above maximum clamp dynamically to MAX
        assertEquals(FontSizeHelper.MAX_INPUT_SIZE, FontSizeHelper.getInputSizeSp("999"));
        assertEquals(FontSizeHelper.MAX_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("999"));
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
                FontSizeHelper.sizeTier(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE,
                FontSizeHelper.sizeTier(FontSizeHelper.MAX_INPUT_SIZE, FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));

        assertEquals(FontSizeHelper.TIER_SMALL,
                FontSizeHelper.sizeTier(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE,
                FontSizeHelper.sizeTier(FontSizeHelper.MAX_OUTPUT_SIZE, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
    }
}
