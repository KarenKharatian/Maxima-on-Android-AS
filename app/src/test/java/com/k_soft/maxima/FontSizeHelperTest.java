package com.k_soft.maxima;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FontSizeHelperTest {

    // ---------------------------------------------------------------
    // Constants
    // ---------------------------------------------------------------

    @Test
    public void constantsHaveExpectedValues() {
        // Pinned on purpose: if a constant changes, this test must be updated consciously.
        assertEquals("fontSize1", FontSizeHelper.KEY_INPUT_FONT_SIZE);
        assertEquals("fontSize2", FontSizeHelper.KEY_OUTPUT_FONT_SIZE);

        assertEquals(20, FontSizeHelper.DEFAULT_INPUT_SIZE);
        assertEquals(12, FontSizeHelper.MIN_INPUT_SIZE);
        assertEquals(36, FontSizeHelper.MAX_INPUT_SIZE);

        assertEquals(30, FontSizeHelper.DEFAULT_OUTPUT_SIZE);
        assertEquals(16, FontSizeHelper.MIN_OUTPUT_SIZE);
        assertEquals(48, FontSizeHelper.MAX_OUTPUT_SIZE);
    }

    @Test
    public void tierConstantsAreDistinctAndOrdered() {
        assertTrue(FontSizeHelper.TIER_SMALL < FontSizeHelper.TIER_MEDIUM);
        assertTrue(FontSizeHelper.TIER_MEDIUM < FontSizeHelper.TIER_LARGE);
        assertTrue(FontSizeHelper.TIER_LARGE < FontSizeHelper.TIER_EXTRA_LARGE);
    }

    @Test
    public void tierRatiosAreAscendingAndInsideUnitInterval() {
        assertTrue(0.0 < FontSizeHelper.TIER_SMALL_UPPER_RATIO);
        assertTrue(FontSizeHelper.TIER_SMALL_UPPER_RATIO < FontSizeHelper.TIER_MEDIUM_UPPER_RATIO);
        assertTrue(FontSizeHelper.TIER_MEDIUM_UPPER_RATIO < FontSizeHelper.TIER_LARGE_UPPER_RATIO);
        assertTrue(FontSizeHelper.TIER_LARGE_UPPER_RATIO < 1.0);
    }

    @Test
    public void rangesAreValid() {
        assertTrue(FontSizeHelper.MIN_INPUT_SIZE < FontSizeHelper.MAX_INPUT_SIZE);
        assertTrue(FontSizeHelper.MIN_OUTPUT_SIZE < FontSizeHelper.MAX_OUTPUT_SIZE);
    }

    // ---------------------------------------------------------------
    // Parsing and clamping
    // ---------------------------------------------------------------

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
    public void parseAndClampFallsBackToDefaultForNonIntegerInput() {
        // Decimals, int overflow and mixed text are not valid integers.
        assertEquals(FontSizeHelper.DEFAULT_INPUT_SIZE, FontSizeHelper.getInputSizeSp("12.5"));
        assertEquals(FontSizeHelper.DEFAULT_INPUT_SIZE, FontSizeHelper.getInputSizeSp("99999999999"));
        assertEquals(FontSizeHelper.DEFAULT_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("20px"));
        assertEquals(FontSizeHelper.DEFAULT_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("1 2"));
    }

    @Test
    public void parseAndClampTrimsWhitespace() {
        assertEquals(24, FontSizeHelper.getInputSizeSp(" 24 "));
        assertEquals(FontSizeHelper.DEFAULT_INPUT_SIZE, FontSizeHelper.getInputSizeSp("   "));
        assertEquals(32, FontSizeHelper.getOutputSizePx("\t32\n"));
        assertEquals(FontSizeHelper.DEFAULT_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx(" \t "));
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
        // Values below minimum clamp to MIN
        assertEquals(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.getInputSizeSp("0"));
        assertEquals(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("0"));
        assertEquals(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.getInputSizeSp("-5"));
        assertEquals(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("-5"));

        // Values above maximum clamp to MAX
        assertEquals(FontSizeHelper.MAX_INPUT_SIZE, FontSizeHelper.getInputSizeSp("999"));
        assertEquals(FontSizeHelper.MAX_OUTPUT_SIZE, FontSizeHelper.getOutputSizePx("999"));
    }

    @Test
    public void parseAndClampHandlesExactAndAdjacentBoundaries() {
        // Input range 12..36
        assertEquals(12, FontSizeHelper.getInputSizeSp("11"));
        assertEquals(12, FontSizeHelper.getInputSizeSp("12"));
        assertEquals(13, FontSizeHelper.getInputSizeSp("13"));
        assertEquals(35, FontSizeHelper.getInputSizeSp("35"));
        assertEquals(36, FontSizeHelper.getInputSizeSp("36"));
        assertEquals(36, FontSizeHelper.getInputSizeSp("37"));

        // Output range 16..48
        assertEquals(16, FontSizeHelper.getOutputSizePx("15"));
        assertEquals(16, FontSizeHelper.getOutputSizePx("16"));
        assertEquals(17, FontSizeHelper.getOutputSizePx("17"));
        assertEquals(47, FontSizeHelper.getOutputSizePx("47"));
        assertEquals(48, FontSizeHelper.getOutputSizePx("48"));
        assertEquals(48, FontSizeHelper.getOutputSizePx("49"));
    }

    @Test
    public void parseAndClampKeepsInRangeValuesUnchanged() {
        assertEquals(18, FontSizeHelper.getInputSizeSp("18"));
        assertEquals(19, FontSizeHelper.getInputSizeSp("19"));
        assertEquals(23, FontSizeHelper.getOutputSizePx("23"));
    }

    @Test
    public void parseAndClampGenericOverloadUsesGivenRange() {
        assertEquals(5, FontSizeHelper.parseAndClamp("5", 3, 1, 10));
        assertEquals(1, FontSizeHelper.parseAndClamp("-7", 3, 1, 10));
        assertEquals(10, FontSizeHelper.parseAndClamp("70", 3, 1, 10));
        assertEquals(3, FontSizeHelper.parseAndClamp("abc", 3, 1, 10));
        assertEquals(3, FontSizeHelper.parseAndClamp(null, 3, 1, 10));
        // An out-of-range default is clamped as well.
        assertEquals(10, FontSizeHelper.parseAndClamp(null, 100, 1, 10));
        assertEquals(1, FontSizeHelper.parseAndClamp("", -100, 1, 10));
    }

    @Test
    public void clampReturnsValueMinOrMax() {
        assertEquals(5, FontSizeHelper.clamp(5, 1, 10));
        assertEquals(1, FontSizeHelper.clamp(1, 1, 10));
        assertEquals(10, FontSizeHelper.clamp(10, 1, 10));
        assertEquals(1, FontSizeHelper.clamp(0, 1, 10));
        assertEquals(10, FontSizeHelper.clamp(11, 1, 10));
        assertEquals(Integer.MAX_VALUE, FontSizeHelper.clamp(Integer.MAX_VALUE, 1, Integer.MAX_VALUE));
        assertEquals(1, FontSizeHelper.clamp(Integer.MIN_VALUE, 1, 10));
    }

    // ---------------------------------------------------------------
    // Progress <-> size conversion (step is always 1)
    // ---------------------------------------------------------------

    @Test
    public void maxProgressIsRangeWidthWithMinimumOfOne() {
        assertEquals(24, FontSizeHelper.maxProgress(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(32, FontSizeHelper.maxProgress(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
        // Degenerate and inverted ranges never produce a zero/negative max.
        assertEquals(1, FontSizeHelper.maxProgress(5, 5));
        assertEquals(1, FontSizeHelper.maxProgress(10, 5));
    }

    @Test
    public void sizeToProgressIsOffsetFromMinAndClamped() {
        assertEquals(0, FontSizeHelper.sizeToProgress(FontSizeHelper.MIN_INPUT_SIZE,
                FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(8, FontSizeHelper.sizeToProgress(FontSizeHelper.DEFAULT_INPUT_SIZE,
                FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));
        assertEquals(24, FontSizeHelper.sizeToProgress(FontSizeHelper.MAX_INPUT_SIZE,
                FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE));

        assertEquals(14, FontSizeHelper.sizeToProgress(FontSizeHelper.DEFAULT_OUTPUT_SIZE,
                FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));

        // Out-of-range sizes are clamped first.
        assertEquals(0, FontSizeHelper.sizeToProgress(-100, 12, 36));
        assertEquals(24, FontSizeHelper.sizeToProgress(1000, 12, 36));
    }

    @Test
    public void progressToSizeIsOffsetFromMinAndClamped() {
        assertEquals(12, FontSizeHelper.progressToSize(0, 12, 36));
        assertEquals(20, FontSizeHelper.progressToSize(8, 12, 36));
        assertEquals(36, FontSizeHelper.progressToSize(24, 12, 36));

        // Out-of-range progress values are clamped.
        assertEquals(12, FontSizeHelper.progressToSize(-5, 12, 36));
        assertEquals(36, FontSizeHelper.progressToSize(1000, 12, 36));
    }

    @Test
    public void progressAndSizeHandleDegenerateRange() {
        assertEquals(0, FontSizeHelper.sizeToProgress(20, 20, 20));
        assertEquals(20, FontSizeHelper.progressToSize(0, 20, 20));
        // maxProgress is 1 here, but the result must still stay within [min, max].
        assertEquals(20, FontSizeHelper.progressToSize(1, 20, 20));
    }

    @Test
    public void progressAndSizeRoundTrip() {
        assertRoundTrip(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE);
        assertRoundTrip(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE);
    }

    @Test
    public void sizeAndProgressRoundTripFromSizeSide() {
        assertSizeRoundTrip(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE);
        assertSizeRoundTrip(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE);
    }

    private static void assertRoundTrip(int min, int max) {
        int maxProgress = FontSizeHelper.maxProgress(min, max);
        for (int p = 0; p <= maxProgress; p++) {
            int size = FontSizeHelper.progressToSize(p, min, max);
            assertEquals(p, FontSizeHelper.sizeToProgress(size, min, max));
        }
    }

    private static void assertSizeRoundTrip(int min, int max) {
        for (int size = min; size <= max; size++) {
            int progress = FontSizeHelper.sizeToProgress(size, min, max);
            assertEquals(size, FontSizeHelper.progressToSize(progress, min, max));
        }
    }

    // ---------------------------------------------------------------
    // Size tiers
    // ---------------------------------------------------------------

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
    public void sizeTierInputRangeBoundaries() {
        // Input range 12..36 (width 24). Upper ratios are exclusive:
        // ratio < 0.25 -> Small, < 0.50 -> Medium, < 0.75 -> Large, otherwise Extra Large.
        int min = FontSizeHelper.MIN_INPUT_SIZE;
        int max = FontSizeHelper.MAX_INPUT_SIZE;

        // 17 -> 5/24 ~0.21 (Small); 18 -> 6/24 = 0.25 (Medium)
        assertEquals(FontSizeHelper.TIER_SMALL, FontSizeHelper.sizeTier(17, min, max));
        assertEquals(FontSizeHelper.TIER_MEDIUM, FontSizeHelper.sizeTier(18, min, max));

        // 23 -> 11/24 ~0.46 (Medium); 24 -> 12/24 = 0.50 (Large)
        assertEquals(FontSizeHelper.TIER_MEDIUM, FontSizeHelper.sizeTier(23, min, max));
        assertEquals(FontSizeHelper.TIER_LARGE, FontSizeHelper.sizeTier(24, min, max));

        // 29 -> 17/24 ~0.71 (Large); 30 -> 18/24 = 0.75 (Extra Large)
        assertEquals(FontSizeHelper.TIER_LARGE, FontSizeHelper.sizeTier(29, min, max));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE, FontSizeHelper.sizeTier(30, min, max));
    }

    @Test
    public void sizeTierOutputRangeBoundaries() {
        // Output range 16..48 (width 32).
        int min = FontSizeHelper.MIN_OUTPUT_SIZE;
        int max = FontSizeHelper.MAX_OUTPUT_SIZE;

        // 23 -> 7/32 ~0.22 (Small); 24 -> 8/32 = 0.25 (Medium)
        assertEquals(FontSizeHelper.TIER_SMALL, FontSizeHelper.sizeTier(23, min, max));
        assertEquals(FontSizeHelper.TIER_MEDIUM, FontSizeHelper.sizeTier(24, min, max));

        // 31 -> 15/32 ~0.47 (Medium); 32 -> 16/32 = 0.50 (Large)
        assertEquals(FontSizeHelper.TIER_MEDIUM, FontSizeHelper.sizeTier(31, min, max));
        assertEquals(FontSizeHelper.TIER_LARGE, FontSizeHelper.sizeTier(32, min, max));

        // 39 -> 23/32 ~0.72 (Large); 40 -> 24/32 = 0.75 (Extra Large)
        assertEquals(FontSizeHelper.TIER_LARGE, FontSizeHelper.sizeTier(39, min, max));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE, FontSizeHelper.sizeTier(40, min, max));
    }

    @Test
    public void sizeTierIsMonotonicAcrossWholeRange() {
        assertTierMonotonic(FontSizeHelper.MIN_INPUT_SIZE, FontSizeHelper.MAX_INPUT_SIZE);
        assertTierMonotonic(FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE);
    }

    private static void assertTierMonotonic(int min, int max) {
        int previous = FontSizeHelper.sizeTier(min, min, max);
        for (int size = min + 1; size <= max; size++) {
            int current = FontSizeHelper.sizeTier(size, min, max);
            assertTrue("Tier must never decrease as size grows (size=" + size + ")", current >= previous);
            previous = current;
        }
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
        assertEquals(FontSizeHelper.TIER_SMALL,
                FontSizeHelper.sizeTier(-100, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
        assertEquals(FontSizeHelper.TIER_EXTRA_LARGE,
                FontSizeHelper.sizeTier(1000, FontSizeHelper.MIN_OUTPUT_SIZE, FontSizeHelper.MAX_OUTPUT_SIZE));
    }
}