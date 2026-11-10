package com.example.rentdavao.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;

import java.util.HashSet;
import java.util.Set;

/** Remembers each user's hearted listings on this phone. Nothing is stored in Firebase. */
public final class Favorites {

    private static final String PREFS = "favorites";

    private Favorites() {
    }

    public static boolean contains(Context context, String listingId) {
        return prefs(context).getStringSet(userKey(), new HashSet<>()).contains(listingId);
    }

    /** Adds or removes the listing and returns whether it is now a favorite. */
    public static boolean toggle(Context context, String listingId) {
        Set<String> favorites =
                new HashSet<>(prefs(context).getStringSet(userKey(), new HashSet<>()));
        boolean nowFavorite = !favorites.remove(listingId);
        if (nowFavorite) {
            favorites.add(listingId);
        }
        prefs(context).edit().putStringSet(userKey(), favorites).apply();
        return nowFavorite;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String userKey() {
        return FirebaseAuth.getInstance().getUid();
    }
}
