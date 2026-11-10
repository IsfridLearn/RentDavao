package com.example.rentdavao.util;

import android.content.Context;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;

import com.example.rentdavao.R;

import java.util.Locale;

/** Formats a price with the amount large and the "/ day" part smaller. */
public final class PriceText {

    private static final float PERIOD_SIZE = 0.75f;

    private PriceText() {
    }

    public static CharSequence format(Context context, double price, String period) {
        String amount = context.getString(R.string.price_amount,
                String.format(Locale.US, "%,.0f", price));
        String text = context.getString(R.string.price_tag, amount, period);
        SpannableString styled = new SpannableString(text);
        styled.setSpan(new RelativeSizeSpan(PERIOD_SIZE), amount.length(), text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return styled;
    }
}
