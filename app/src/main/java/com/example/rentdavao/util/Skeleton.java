package com.example.rentdavao.util;

import android.view.View;
import android.view.animation.AnimationUtils;

import com.example.rentdavao.R;

/** Starts and stops the gray pulsing cards shown while listings load. */
public final class Skeleton {

    private Skeleton() {
    }

    public static void show(View skeleton) {
        skeleton.setVisibility(View.VISIBLE);
        skeleton.startAnimation(
                AnimationUtils.loadAnimation(skeleton.getContext(), R.anim.skeleton_pulse));
    }

    public static void hide(View skeleton) {
        skeleton.clearAnimation();
        skeleton.setVisibility(View.GONE);
    }
}
