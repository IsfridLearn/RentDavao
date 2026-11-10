package com.example.rentdavao.auth;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.rentdavao.R;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.example.rentdavao.util.RentalTagBackground;
import com.google.android.material.button.MaterialButton;

public class OnboardingActivity extends AppCompatActivity {

    private static final String PREFS = "onboarding";
    private static final String KEY_SEEN = "seen";

    private static final int[][] PAGES = {
            {R.string.onboarding_tag_1, R.string.onboarding_title_1, R.string.onboarding_body_1},
            {R.string.onboarding_tag_2, R.string.onboarding_title_2, R.string.onboarding_body_2},
            {R.string.onboarding_tag_3, R.string.onboarding_title_3, R.string.onboarding_body_3},
    };

    private ViewPager2 pager;
    private LinearLayout dots;
    private MaterialButton nextButton;

    public static boolean hasBeenSeen(Context context) {
        return context.getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(KEY_SEEN, false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onboarding);
        EdgeToEdgeHelper.applyInsets(findViewById(R.id.main));

        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(false);
        bars.setAppearanceLightNavigationBars(false);

        pager = findViewById(R.id.pager);
        dots = findViewById(R.id.dots);
        nextButton = findViewById(R.id.nextButton);

        pager.setAdapter(new PagesAdapter());
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                // Waits for the pager to finish laying out, or the first page's dots get lost.
                dots.post(() -> showPosition(position));
            }
        });

        nextButton.setOnClickListener(v -> {
            int next = pager.getCurrentItem() + 1;
            if (next < PAGES.length) {
                pager.setCurrentItem(next);
            } else {
                finishOnboarding();
            }
        });
        findViewById(R.id.skipButton).setOnClickListener(v -> finishOnboarding());
    }

    private void showPosition(int position) {
        nextButton.setText(position == PAGES.length - 1
                ? R.string.action_get_started : R.string.action_next);

        float density = getResources().getDisplayMetrics().density;
        dots.removeAllViews();
        for (int i = 0; i < PAGES.length; i++) {
            boolean current = i == position;
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(4 * density);
            shape.setColor(ContextCompat.getColor(this, R.color.brand_light));
            shape.setAlpha(current ? 255 : 90);

            View dot = new View(this);
            dot.setBackground(shape);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    (int) ((current ? 24 : 8) * density), (int) (8 * density));
            params.setMarginEnd((int) (6 * density));
            dots.addView(dot, params);
        }
    }

    private void finishOnboarding() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_SEEN, true).apply();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private static final class PagesAdapter extends RecyclerView.Adapter<PageHolder> {
        @NonNull
        @Override
        public PageHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new PageHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_onboarding_page, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull PageHolder holder, int position) {
            holder.tag.setText(PAGES[position][0]);
            holder.headline.setText(PAGES[position][1]);
            holder.body.setText(PAGES[position][2]);
        }

        @Override
        public int getItemCount() {
            return PAGES.length;
        }
    }

    private static final class PageHolder extends RecyclerView.ViewHolder {
        final TextView tag;
        final TextView headline;
        final TextView body;

        PageHolder(@NonNull View itemView) {
            super(itemView);
            tag = itemView.findViewById(R.id.tag);
            headline = itemView.findViewById(R.id.headline);
            body = itemView.findViewById(R.id.body);
            tag.setBackground(RentalTagBackground.create(itemView.getContext(), R.color.brand_light));
        }
    }
}
