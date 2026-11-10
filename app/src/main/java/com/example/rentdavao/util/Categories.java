package com.example.rentdavao.util;

import androidx.annotation.DrawableRes;

import com.example.rentdavao.R;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** The rental categories offered across the app, and each one's icon. */
public final class Categories {

    public static final String ALL = "All";

    public static final List<String> NAMES = Collections.unmodifiableList(Arrays.asList(
            "Properties", "Vehicles", "Gadgets", "Events", "Equipment", "Fashion"));

    private Categories() {
    }

    @DrawableRes
    public static int icon(String category) {
        if ("Properties".equals(category)) {
            return R.drawable.ic_home;
        }
        if ("Vehicles".equals(category)) {
            return R.drawable.ic_cat_vehicles;
        }
        if ("Gadgets".equals(category)) {
            return R.drawable.ic_cat_gadgets;
        }
        if ("Events".equals(category)) {
            return R.drawable.ic_cat_events;
        }
        if ("Equipment".equals(category)) {
            return R.drawable.ic_cat_equipment;
        }
        if ("Fashion".equals(category)) {
            return R.drawable.ic_cat_fashion;
        }
        return R.drawable.ic_cat_all;
    }
}
