package com.example.rentdavao.util;

import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Keeps screen content clear of the status bar, navigation bar and keyboard. */
public final class EdgeToEdgeHelper {

    private EdgeToEdgeHelper() {
    }

    public static void applyInsets(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        });
    }

    /** For screens whose photo runs behind the status bar: only pads the bottom. */
    public static void applyBottomInset(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(insets.left, 0, insets.right, insets.bottom);
            return windowInsets;
        });
    }

    /** Adds the status bar's height to a view's own top padding. */
    public static void padBelowStatusBar(View view) {
        int basePadding = view.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(view, (target, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars());
            target.setPadding(target.getPaddingLeft(), basePadding + insets.top,
                    target.getPaddingRight(), target.getPaddingBottom());
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(view);
    }

    /** Moves a floating button so it sits below the status bar. */
    public static void placeBelowStatusBar(View view, int extraPixels) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (target, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars());
            ViewGroup.MarginLayoutParams params =
                    (ViewGroup.MarginLayoutParams) target.getLayoutParams();
            params.topMargin = insets.top + extraPixels;
            target.setLayoutParams(params);
            return windowInsets;
        });
    }
}
