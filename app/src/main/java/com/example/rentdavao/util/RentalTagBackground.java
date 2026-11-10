package com.example.rentdavao.util;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.android.material.shape.EdgeTreatment;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.google.android.material.shape.ShapePath;

/** Draws RentDavao's price tag: a label with a round notch cut out of its left edge. */
public final class RentalTagBackground {

    private static final float CORNER_DP = 8;
    private static final float NOTCH_RADIUS_DP = 4;

    private RentalTagBackground() {
    }

    public static Drawable create(Context context, @ColorRes int color) {
        float density = context.getResources().getDisplayMetrics().density;
        ShapeAppearanceModel shape = new ShapeAppearanceModel.Builder()
                .setTopRightCornerSize(CORNER_DP * density)
                .setBottomRightCornerSize(CORNER_DP * density)
                .setLeftEdge(new NotchEdge(NOTCH_RADIUS_DP * density))
                .build();

        MaterialShapeDrawable drawable = new MaterialShapeDrawable(shape);
        drawable.setFillColor(ColorStateList.valueOf(
                ContextCompat.getColor(context, color)));
        return drawable;
    }

    private static final class NotchEdge extends EdgeTreatment {
        private final float radius;

        NotchEdge(float radius) {
            this.radius = radius;
        }

        @Override
        public void getEdgePath(float length, float center, float interpolation,
                @NonNull ShapePath path) {
            path.lineTo(center - radius, 0);
            path.addArc(center - radius, -radius, center + radius, radius, 180, -180);
            path.lineTo(length, 0);
        }
    }
}
