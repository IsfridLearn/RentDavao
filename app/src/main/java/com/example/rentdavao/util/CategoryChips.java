package com.example.rentdavao.util;

import android.view.LayoutInflater;
import android.view.View;

import com.example.rentdavao.R;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Fills a ChipGroup with "All" plus every category. Used by Home and Browse. */
public final class CategoryChips {

    private CategoryChips() {
    }

    public static void populate(ChipGroup group, Consumer<String> onCategorySelected) {
        LayoutInflater inflater = LayoutInflater.from(group.getContext());
        List<String> names = new ArrayList<>();
        names.add(Categories.ALL);
        names.addAll(Categories.NAMES);

        for (String name : names) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_category_chip, group, false);
            chip.setId(View.generateViewId());
            chip.setText(name);
            chip.setChipIconResource(Categories.icon(name));
            chip.setChecked(Categories.ALL.equals(name));
            chip.setOnClickListener(v -> onCategorySelected.accept(name));
            group.addView(chip);
        }
    }
}
