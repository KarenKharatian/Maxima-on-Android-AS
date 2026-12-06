/*
    Copyright (C) 2026 Karen Kharatian (https://github.com/KarenKharatian)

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

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.preference.DialogPreference;
import android.preference.PreferenceManager;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Slider-based preference for command input and formula output font sizes,
 * displaying human-readable labels (Small/Medium/Large/Extra large), explicit
 * units (sp/px), and a live preview inside the dialog.
 */
public final class FontSizePreference extends DialogPreference {
    private static final String PREVIEW_MODE_FORMULA = "formula";
    private static final String PREVIEW_MODE_INPUT = "input";

    private int minSize = FontSizeHelper.MIN_INPUT_SIZE;
    private int maxSize = FontSizeHelper.MAX_INPUT_SIZE;
    private int stepSize = FontSizeHelper.STEP_INPUT_SIZE;
    private int defaultSize = FontSizeHelper.DEFAULT_INPUT_SIZE;
    private String sizeUnit = "sp";
    private String previewMode = PREVIEW_MODE_INPUT;

    private int currentSize = FontSizeHelper.DEFAULT_INPUT_SIZE;
    private int pendingSize = FontSizeHelper.DEFAULT_INPUT_SIZE;

    private TextView valueLabel;
    private TextView previewText;
    private TextView previewFallback;
    private WebView previewWebView;
    private float previewWebScale = 1.5f;

    public FontSizePreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context, attrs);
    }

    public FontSizePreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    public FontSizePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        setDialogLayoutResource(R.layout.pref_font_size_dialog);
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.FontSizePreference);
            try {
                minSize = a.getInt(R.styleable.FontSizePreference_minSize, FontSizeHelper.MIN_INPUT_SIZE);
                maxSize = a.getInt(R.styleable.FontSizePreference_maxSize, FontSizeHelper.MAX_INPUT_SIZE);
                stepSize = Math.max(1, a.getInt(R.styleable.FontSizePreference_stepSize, FontSizeHelper.STEP_INPUT_SIZE));
                String unitAttr = a.getString(R.styleable.FontSizePreference_sizeUnit);
                if (unitAttr != null && !unitAttr.isEmpty()) {
                    sizeUnit = unitAttr;
                }
                String modeAttr = a.getString(R.styleable.FontSizePreference_previewMode);
                if (modeAttr != null && !modeAttr.isEmpty()) {
                    previewMode = modeAttr;
                }
            } finally {
                a.recycle();
            }
        }
        defaultSize = FontSizeHelper.clampAndSnap(FontSizeHelper.DEFAULT_INPUT_SIZE, minSize, maxSize, stepSize);
        currentSize = defaultSize;
    }

    @Override
    protected Object onGetDefaultValue(TypedArray a, int index) {
        String value = a.getString(index);
        defaultSize = FontSizeHelper.parseAndClamp(value, defaultSize, minSize, maxSize, stepSize);
        return String.valueOf(defaultSize);
    }

    @Override
    protected void onSetInitialValue(boolean restorePersistedValue, Object defaultValue) {
        String fallback = defaultValue instanceof String
                ? (String) defaultValue
                : String.valueOf(defaultSize);
        String raw = fallback;
        if (restorePersistedValue) {
            try {
                raw = getPersistedString(fallback);
            } catch (ClassCastException e) {
                raw = fallback;
            }
        }
        currentSize = FontSizeHelper.parseAndClamp(raw, defaultSize, minSize, maxSize, stepSize);
        if (!restorePersistedValue) {
            persistString(String.valueOf(currentSize));
        }
        refreshSummary();
    }

    void refreshSummary() {
        setSummary(formatSizeLabel(currentSize));
    }

    @Override
    protected void onBindDialogView(View view) {
        super.onBindDialogView(view);
        Context context = getContext();
        boolean isDark = ThemeHelper.isDarkMode(context);

        pendingSize = FontSizeHelper.clampAndSnap(currentSize, minSize, maxSize, stepSize);

        valueLabel = view.findViewById(R.id.fontSizeValueLabel);
        SeekBar seekBar = view.findViewById(R.id.fontSizeSeekBar);
        TextView minLabel = view.findViewById(R.id.fontSizeMinLabel);
        TextView defaultLabel = view.findViewById(R.id.fontSizeDefaultLabel);
        TextView maxLabel = view.findViewById(R.id.fontSizeMaxLabel);
        View previewContainer = view.findViewById(R.id.fontSizePreviewContainer);
        previewText = view.findViewById(R.id.fontSizePreviewText);
        previewWebView = view.findViewById(R.id.fontSizePreviewWebView);
        previewFallback = view.findViewById(R.id.fontSizePreviewFallback);

        minLabel.setText(context.getString(R.string.pref_font_size_bound_format, minSize, sizeUnit));
        defaultLabel.setText(context.getString(R.string.pref_font_size_default_format, defaultSize, sizeUnit));
        maxLabel.setText(context.getString(R.string.pref_font_size_bound_format, maxSize, sizeUnit));

        applyPreviewBoxStyle(previewContainer, context, isDark);

        if (PREVIEW_MODE_FORMULA.equals(previewMode)) {
            setupFormulaPreview(context, isDark);
        } else {
            setupInputPreview(isDark);
        }

        seekBar.setMax(FontSizeHelper.maxProgress(minSize, maxSize, stepSize));
        seekBar.setProgress(FontSizeHelper.sizeToProgress(pendingSize, minSize, maxSize, stepSize));
        updatePreviewAndLabel();

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                pendingSize = FontSizeHelper.progressToSize(progress, minSize, maxSize, stepSize);
                updatePreviewAndLabel();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });

        defaultLabel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seekBar.setProgress(FontSizeHelper.sizeToProgress(defaultSize, minSize, maxSize, stepSize));
            }
        });
    }

    private void applyPreviewBoxStyle(View container, Context context, boolean isDark) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(isDark ? 0xFF1E1E1E : Color.WHITE);
        bg.setCornerRadius(8.0f * density);
        bg.setStroke(Math.max(1, Math.round(density)), isDark ? 0xFF363636 : 0xFFE2E6ED);
        container.setBackground(bg);
    }

    private void setupInputPreview(boolean isDark) {
        previewText.setVisibility(View.VISIBLE);
        previewWebView.setVisibility(View.GONE);
        previewFallback.setVisibility(View.GONE);
        previewText.setTextColor(isDark ? 0xFFE6E6E6 : 0xFF212121);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupFormulaPreview(Context context, boolean isDark) {
        previewText.setVisibility(View.GONE);
        previewFallback.setVisibility(View.VISIBLE);
        previewFallback.setTextColor(isDark ? 0xFFE6E6E6 : 0xFF111111);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        previewWebScale = prefs.getFloat("maxima main scale", 1.5f);

        previewWebView.setVisibility(View.VISIBLE);
        previewWebView.setBackgroundColor(isDark ? 0xFF1E1E1E : Color.WHITE);
        previewWebView.getSettings().setJavaScriptEnabled(true);
        previewWebView.setVerticalScrollBarEnabled(false);
        previewWebView.setHorizontalScrollBarEnabled(true);
        previewWebView.setInitialScale((int) (100 * previewWebScale));
        previewWebView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void onReady() {
                if (previewFallback != null) {
                    previewFallback.post(new Runnable() {
                        @Override
                        public void run() {
                            if (previewFallback != null) {
                                previewFallback.setVisibility(View.GONE);
                            }
                        }
                    });
                }
            }
        }, "MOAPreview");
        previewWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript(
                        "if (window.setPreviewSize) window.setPreviewSize(" + pendingSize + ");",
                        null);
            }
        });
        previewWebView.loadDataWithBaseURL(
                "file:///android_asset/",
                buildFormulaPreviewHtml(isDark, pendingSize),
                "text/html",
                "UTF-8",
                null);
    }

    private void updatePreviewAndLabel() {
        if (valueLabel != null) {
            valueLabel.setText(formatSizeLabel(pendingSize));
        }
        if (PREVIEW_MODE_FORMULA.equals(previewMode)) {
            if (previewFallback != null) {
                previewFallback.setTextSize(TypedValue.COMPLEX_UNIT_SP, pendingSize);
            }
            if (previewWebView != null) {
                previewWebView.evaluateJavascript(
                        "if (window.setPreviewSize) window.setPreviewSize(" + pendingSize + ");",
                        null);
            }
        } else if (previewText != null) {
            previewText.setTextSize(TypedValue.COMPLEX_UNIT_SP, pendingSize);
        }
    }

    private String formatSizeLabel(int size) {
        Context context = getContext();
        int tier = FontSizeHelper.sizeTier(size, minSize, maxSize);
        int tierResId;
        switch (tier) {
            case FontSizeHelper.TIER_SMALL:
                tierResId = R.string.pref_font_size_small;
                break;
            case FontSizeHelper.TIER_LARGE:
                tierResId = R.string.pref_font_size_large;
                break;
            case FontSizeHelper.TIER_EXTRA_LARGE:
                tierResId = R.string.pref_font_size_extra_large;
                break;
            case FontSizeHelper.TIER_MEDIUM:
            default:
                tierResId = R.string.pref_font_size_medium;
                break;
        }
        return context.getString(R.string.pref_font_size_summary_format,
                context.getString(tierResId), size, sizeUnit);
    }

    private static String buildFormulaPreviewHtml(boolean isDark, int initialSizePx) {
        String bgColor = isDark ? "#1e1e1e" : "#ffffff";
        String fgColor = isDark ? "#e6e6e6" : "#111111";
        return "<!DOCTYPE html><html><head>"
                + "<meta charset='utf-8'/>"
                + "<style>"
                + "html,body{margin:0;padding:0;width:100%;height:100%;background:" + bgColor + ";color:" + fgColor + ";}"
                + "body{display:flex;align-items:center;justify-content:center;overflow-x:auto;overflow-y:hidden;}"
                + "#previewFormula{visibility:hidden;font-size:" + initialSizePx + "px;padding:4px 8px;}"
                + "</style>"
                + "<script type='text/x-mathjax-config'>"
                + "MathJax.Hub.Config({"
                + "showMathMenu:false,"
                + "messageStyle:'none',"
                + "extensions:['tex2jax.js'],"
                + "jax:['input/TeX','output/SVG'],"
                + "tex2jax:{displayMath:[['$$','$$']]},"
                + "SVG:{availableFonts:['Neo-Euler'],linebreaks:{automatic:false}}"
                + "});"
                + "</script>"
                + "<script type='text/javascript' src='MathJax-2.7.9/MathJax.js?config=TeX-AMS-MML_SVG'></script>"
                + "<script>"
                + "window.setPreviewSize=function(px){"
                + "var el=document.getElementById('previewFormula');"
                + "if(el){el.style.fontSize=px+'px';}"
                + "};"
                + "window.addEventListener('DOMContentLoaded',function(){"
                + "if(window.MathJax&&MathJax.Hub){"
                + "MathJax.Hub.Queue(function(){"
                + "var el=document.getElementById('previewFormula');"
                + "if(el){el.style.visibility='visible';}"
                + "if(window.MOAPreview&&window.MOAPreview.onReady){window.MOAPreview.onReady();}"
                + "});"
                + "}"
                + "});"
                + "</script>"
                + "</head><body>"
                + "<div id='previewFormula'>$$\\int_0^\\infty e^{-x}\\sin(x)\\,dx = \\frac{1}{2}$$</div>"
                + "</body></html>";
    }

    @Override
    protected void onDialogClosed(boolean positiveResult) {
        if (previewWebView != null) {
            previewWebView.stopLoading();
            if (previewWebView.getParent() instanceof ViewGroup) {
                ((ViewGroup) previewWebView.getParent()).removeView(previewWebView);
            }
            previewWebView.destroy();
            previewWebView = null;
        }
        valueLabel = null;
        previewText = null;
        previewFallback = null;

        if (positiveResult) {
            currentSize = pendingSize;
            String value = String.valueOf(currentSize);
            if (callChangeListener(value)) {
                persistString(value);
                refreshSummary();
                notifyChanged();
            }
        }
    }
}
