package jp.yhonda;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static jp.yhonda.TestUtil.reliableClick;
import static jp.yhonda.TestUtil.waitUntil;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@LargeTest
@RunWith(AndroidJUnit4.class)
public class MoAPreferenceActivityTest {
    private Context targetContext;
    private String prevFontSize1;
    private String prevFontSize2;

    @Before
    public void saveAndResetPreferences() {
        targetContext = getInstrumentation().getTargetContext();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(targetContext);
        prevFontSize1 = prefs.getString(FontSizeHelper.KEY_INPUT_FONT_SIZE, null);
        prevFontSize2 = prefs.getString(FontSizeHelper.KEY_OUTPUT_FONT_SIZE, null);
        prefs.edit()
                .putString(FontSizeHelper.KEY_INPUT_FONT_SIZE, "20")
                .putString(FontSizeHelper.KEY_OUTPUT_FONT_SIZE, "20")
                .commit();
    }

    @After
    public void restorePreferences() {
        SharedPreferences.Editor editor = PreferenceManager
                .getDefaultSharedPreferences(targetContext)
                .edit();
        if (prevFontSize1 == null) {
            editor.remove(FontSizeHelper.KEY_INPUT_FONT_SIZE);
        } else {
            editor.putString(FontSizeHelper.KEY_INPUT_FONT_SIZE, prevFontSize1);
        }
        if (prevFontSize2 == null) {
            editor.remove(FontSizeHelper.KEY_OUTPUT_FONT_SIZE);
        } else {
            editor.putString(FontSizeHelper.KEY_OUTPUT_FONT_SIZE, prevFontSize2);
        }
        editor.commit();
    }

    @Test
    public void uninitializedPreferencesDefaultTo20() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(targetContext);
        prefs.edit()
                .remove(FontSizeHelper.KEY_INPUT_FONT_SIZE)
                .remove(FontSizeHelper.KEY_OUTPUT_FONT_SIZE)
                .commit();

        try (ActivityScenario<MoAPreferenceActivity> ignored =
                     ActivityScenario.launch(MoAPreferenceActivity.class)) {
            waitUntil(() -> onView(allOf(withText("Medium (20 sp)"), isDisplayed()))
                    .check(matches(isDisplayed())), 10000);
            waitUntil(() -> onView(allOf(withText("Medium (20 px)"), isDisplayed()))
                    .check(matches(isDisplayed())), 10000);

            assertEquals("20", PreferenceManager.getDefaultSharedPreferences(targetContext)
                    .getString(FontSizeHelper.KEY_INPUT_FONT_SIZE, ""));
            assertEquals("20", PreferenceManager.getDefaultSharedPreferences(targetContext)
                    .getString(FontSizeHelper.KEY_OUTPUT_FONT_SIZE, ""));
        }
    }

    @Test
    public void inputFontSizeSliderShowsLivePreviewAndPersistsSelection() {
        try (ActivityScenario<MoAPreferenceActivity> ignored =
                     ActivityScenario.launch(MoAPreferenceActivity.class)) {
            waitUntil(() -> onView(allOf(withText("Medium (20 sp)"), isDisplayed()))
                    .check(matches(isDisplayed())), 10000);

            onView(allOf(withText("Command input text size"), isDisplayed()))
                    .perform(reliableClick());

            waitUntil(() -> onView(withId(R.id.fontSizeSeekBar))
                    .check(matches(isDisplayed())), 10000);
            onView(withId(R.id.fontSizeValueLabel)).check(matches(withText("Medium (20 sp)")));
            onView(withId(R.id.fontSizePreviewText)).check(matches(isDisplayed()));

            float[] previewSizes = new float[2];
            onView(withId(R.id.fontSizePreviewText)).perform(readTextSize(previewSizes, 0));

            // Progress 7 maps to 12 + 7 * 2 = 26 sp ("Large (26 sp)").
            onView(withId(R.id.fontSizeSeekBar)).perform(setSeekBarProgress(7));
            onView(withId(R.id.fontSizeValueLabel)).check(matches(withText("Large (26 sp)")));
            onView(withId(R.id.fontSizePreviewText)).perform(readTextSize(previewSizes, 1));
            assertTrue("Expected live preview text size to increase", previewSizes[1] > previewSizes[0]);

            onView(withId(android.R.id.button1)).perform(click());

            waitUntil(() -> onView(allOf(withText("Large (26 sp)"), isDisplayed()))
                    .check(matches(isDisplayed())), 10000);
            assertEquals("26", PreferenceManager.getDefaultSharedPreferences(targetContext)
                    .getString(FontSizeHelper.KEY_INPUT_FONT_SIZE, ""));
        }
    }

    @Test
    public void outputFormulaFontSizeSliderShowsPreviewAndPersistsSelection() {
        try (ActivityScenario<MoAPreferenceActivity> ignored =
                     ActivityScenario.launch(MoAPreferenceActivity.class)) {
            waitUntil(() -> onView(allOf(withText("Medium (20 px)"), isDisplayed()))
                    .check(matches(isDisplayed())), 10000);

            onView(allOf(withText("Result formula font size"), isDisplayed()))
                    .perform(reliableClick());

            waitUntil(() -> onView(withId(R.id.fontSizeSeekBar))
                    .check(matches(isDisplayed())), 10000);
            onView(withId(R.id.fontSizeValueLabel)).check(matches(withText("Medium (20 px)")));
            onView(withId(R.id.fontSizePreviewWebView)).check(matches(isDisplayed()));

            // Progress 9 maps to 12 + 9 * 2 = 30 px ("Extra large (30 px)").
            onView(withId(R.id.fontSizeSeekBar)).perform(setSeekBarProgress(9));
            onView(withId(R.id.fontSizeValueLabel)).check(matches(withText("Extra large (30 px)")));

            onView(withId(android.R.id.button1)).perform(click());

            waitUntil(() -> onView(allOf(withText("Extra large (30 px)"), isDisplayed()))
                    .check(matches(isDisplayed())), 10000);
            assertEquals("30", PreferenceManager.getDefaultSharedPreferences(targetContext)
                    .getString(FontSizeHelper.KEY_OUTPUT_FONT_SIZE, ""));
        }
    }

    private static ViewAction setSeekBarProgress(final int progress) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(SeekBar.class);
            }

            @Override
            public String getDescription() {
                return "Set SeekBar progress to " + progress;
            }

            @Override
            public void perform(UiController uiController, View view) {
                ((SeekBar) view).setProgress(progress);
            }
        };
    }

    private static ViewAction readTextSize(final float[] out, final int index) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(TextView.class);
            }

            @Override
            public String getDescription() {
                return "Read TextView text size";
            }

            @Override
            public void perform(UiController uiController, View view) {
                out[index] = ((TextView) view).getTextSize();
            }
        };
    }
}
