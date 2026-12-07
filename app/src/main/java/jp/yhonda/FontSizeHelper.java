/*
    Copyright (C) 2026 Karen Kharatian (https://github.com/karen-kharatian)

    This file is part of MaximaOnAndroid.

    This program is free software: you can redistribute it and/or modify
	it under the terms of the GNU General Public License as published by
	the Free Software Foundation, either version 3 of the License, or
	(at your option) any later version.

	This program is distributed in the hope that it will be useful,
	but WITHOUT ANY WARRANTY; without even the implied warranty of
	MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
	GNU General Public License for more details.

	You should have received a copy of the GNU General Public License
	along with this program. If not, see https://www.gnu.org/licenses/.
*/

package jp.yhonda;

/**
 * Pure-Java sizing, clamping, and tier-mapping helpers for input and formula
 * font preferences so all conversions are covered by JVM unit tests.
 *
 * <p>The default/min/max/step constants below are used by both the settings
 * dialog (FontSizePreference) and the code that reads the stored preferences.
 */
final class FontSizeHelper {
    static final String KEY_INPUT_FONT_SIZE = "fontSize1";
    static final String KEY_OUTPUT_FONT_SIZE = "fontSize2";

    // NOTE: The default/min/max/step values below are the single source of
    // truth. FontSizePreference (the settings dialog) uses them too, so
    // changing them here is enough; preference.xml no longer declares them.

    static final int DEFAULT_INPUT_SIZE = 22;
    static final int MIN_INPUT_SIZE = 12;
    static final int MAX_INPUT_SIZE = 36;
    static final int STEP_INPUT_SIZE = 2;

    static final int DEFAULT_OUTPUT_SIZE = 30;
    static final int MIN_OUTPUT_SIZE = 16;
    static final int MAX_OUTPUT_SIZE = 48;
    static final int STEP_OUTPUT_SIZE = 2;

    static final int TIER_SMALL = 0;
    static final int TIER_MEDIUM = 1;
    static final int TIER_LARGE = 2;
    static final int TIER_EXTRA_LARGE = 3;

    // Tier boundaries as a fraction of the (min..max) range: a size whose
    // position in the range is below the given ratio belongs to that tier.
    // They are chosen so that both default sizes (22 sp and 30 px) fall into
    // the Medium tier.
    static final double TIER_SMALL_UPPER_RATIO = 0.15;
    static final double TIER_MEDIUM_UPPER_RATIO = 0.48;
    static final double TIER_LARGE_UPPER_RATIO = 0.74;

    private FontSizeHelper() {
    }

    static int getInputSizeSp(String raw) {
        return parseAndClamp(raw, DEFAULT_INPUT_SIZE, MIN_INPUT_SIZE, MAX_INPUT_SIZE, STEP_INPUT_SIZE);
    }

    static int getOutputSizePx(String raw) {
        return parseAndClamp(raw, DEFAULT_OUTPUT_SIZE, MIN_OUTPUT_SIZE, MAX_OUTPUT_SIZE, STEP_OUTPUT_SIZE);
    }

    static int parseAndClamp(String raw, int defaultValue, int min, int max, int step) {
        if (raw == null) {
            return clampAndSnap(defaultValue, min, max, step);
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return clampAndSnap(defaultValue, min, max, step);
        }
        try {
            return clampAndSnap(Integer.parseInt(trimmed), min, max, step);
        } catch (NumberFormatException e) {
            return clampAndSnap(defaultValue, min, max, step);
        }
    }

    static int clampAndSnap(int value, int min, int max, int step) {
        int safeStep = Math.max(1, step);
        int clamped = Math.max(min, Math.min(max, value));
        int snapped = min + Math.round((float) (clamped - min) / safeStep) * safeStep;
        return Math.max(min, Math.min(max, snapped));
    }

    static int maxProgress(int min, int max, int step) {
        int safeStep = Math.max(1, step);
        return Math.max(1, (max - min) / safeStep);
    }

    static int sizeToProgress(int size, int min, int max, int step) {
        int safeStep = Math.max(1, step);
        int normalized = clampAndSnap(size, min, max, safeStep);
        return (normalized - min) / safeStep;
    }

    static int progressToSize(int progress, int min, int max, int step) {
        int safeStep = Math.max(1, step);
        int clampedProgress = Math.max(0, Math.min(maxProgress(min, max, safeStep), progress));
        return clampAndSnap(min + clampedProgress * safeStep, min, max, safeStep);
    }

    static int sizeTier(int size, int min, int max) {
        if (max <= min) {
            return TIER_MEDIUM;
        }
        int clamped = Math.max(min, Math.min(max, size));
        double ratio = (double) (clamped - min) / (double) (max - min);
        if (ratio < TIER_SMALL_UPPER_RATIO) {
            return TIER_SMALL;
        }
        if (ratio < TIER_MEDIUM_UPPER_RATIO) {
            return TIER_MEDIUM;
        }
        if (ratio < TIER_LARGE_UPPER_RATIO) {
            return TIER_LARGE;
        }
        return TIER_EXTRA_LARGE;
    }
}