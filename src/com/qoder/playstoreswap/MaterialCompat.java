package com.qoder.playstoreswap;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.TextView;

final class MaterialCompat {

    private MaterialCompat() {
    }

    private static boolean has(int api) {
        return Build.VERSION.SDK_INT >= api;
    }

    static void setBackground(View view, Drawable drawable) {
        if (has(16)) {
            view.setBackground(drawable);
        } else {
            view.setBackgroundDrawable(drawable);
        }
    }

    static void setElevation(View view, float px) {
        if (has(21)) {
            view.setElevation(px);
        }
    }

    static void setLetterSpacing(TextView view, float value) {
        if (has(21)) {
            view.setLetterSpacing(value);
        }
    }

    static void setAllCaps(TextView view, boolean allCaps) {
        if (has(14)) {
            view.setAllCaps(allCaps);
        } else if (allCaps) {
            view.setText(view.getText().toString().toUpperCase());
        }
    }

    static void noStateAnimator(Button button) {
        if (has(21)) {
            button.setStateListAnimator(null);
        }
    }

    static void setAlpha(View view, float alpha) {
        if (has(11)) {
            view.setAlpha(alpha);
        }
    }

    static void tintRadio(RadioButton button, int checked, int unchecked) {
        if (has(21)) {
            button.setButtonTintList(new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{checked, unchecked}));
        }
    }

    static Typeface medium() {
        if (has(21)) {
            return Typeface.create("sans-serif-medium", Typeface.NORMAL);
        }
        return Typeface.DEFAULT_BOLD;
    }

    static Drawable rippleOver(int rippleColor, Drawable content) {
        if (has(21)) {
            return Api21.ripple(rippleColor, content);
        }
        return content;
    }

    static Drawable rowBackground(int checkedColor, int radiusPx, int rippleColor) {
        GradientDrawable checked = new GradientDrawable();
        checked.setColor(checkedColor);
        checked.setCornerRadius(radiusPx);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(0x00000000);
        normal.setCornerRadius(radiusPx);
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_checked}, checked);
        states.addState(new int[]{}, normal);
        if (has(21)) {
            return Api21.ripple(rippleColor, states);
        }
        return states;
    }
}
