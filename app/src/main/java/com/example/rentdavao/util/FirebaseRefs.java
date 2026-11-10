package com.example.rentdavao.util;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.example.rentdavao.model.Listing;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ServerValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The one place that knows where user data lives in Firebase Realtime Database. */
public final class FirebaseRefs {

    private static final String USERS = "users";
    private static final String PUBLIC_PROFILES = "publicProfiles";
    private static final String LISTINGS = "listings";

    private FirebaseRefs() {
    }

    /**
     * Saves a new user's data in two places at once: private details under users/{uid}, and only
     * the name and photo under publicProfiles/{uid} so other users never see the email or phone.
     */
    public static Task<Void> createUserProfile(FirebaseUser user, String fullName, String phone) {
        String uid = user.getUid();
        String photo = user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "";

        Map<String, Object> privateProfile = new HashMap<>();
        privateProfile.put("fullName", fullName);
        privateProfile.put("email", user.getEmail());
        privateProfile.put("phoneNumber", phone);
        privateProfile.put("profileImage", photo);
        privateProfile.put("createdAt", ServerValue.TIMESTAMP);

        Map<String, Object> publicProfile = new HashMap<>();
        publicProfile.put("fullName", fullName);
        publicProfile.put("profileImage", photo);

        Map<String, Object> updates = new HashMap<>();
        updates.put(USERS + "/" + uid, privateProfile);
        updates.put(PUBLIC_PROFILES + "/" + uid, publicProfile);

        return root().updateChildren(updates);
    }

    /** Used after Google login, where the same person may be returning or brand new. */
    public static Task<Void> createUserProfileIfMissing(FirebaseUser user) {
        return root().child(USERS).child(user.getUid()).get().continueWithTask(task -> {
            if (task.getResult().exists()) {
                return Tasks.forResult(null);
            }
            String name = user.getDisplayName() != null ? user.getDisplayName() : "";
            return createUserProfile(user, name, "");
        });
    }

    /** The logged-in user's private data at users/{uid}. */
    public static DatabaseReference currentUser() {
        return root().child(USERS).child(FirebaseAuth.getInstance().getUid());
    }

    /** Updates the private details and the public name together. */
    public static Task<Void> updateCurrentUserProfile(String fullName, String phone) {
        String uid = FirebaseAuth.getInstance().getUid();
        Map<String, Object> updates = new HashMap<>();
        updates.put(USERS + "/" + uid + "/fullName", fullName);
        updates.put(USERS + "/" + uid + "/phoneNumber", phone);
        updates.put(PUBLIC_PROFILES + "/" + uid + "/fullName", fullName);
        return root().updateChildren(updates);
    }

    /** A user's public name and photo, the only details other users may see. */
    public static DatabaseReference publicProfile(String uid) {
        return root().child(PUBLIC_PROFILES).child(uid);
    }

    public static DatabaseReference listings() {
        return root().child(LISTINGS);
    }

    /** Only the listings created by the logged-in user. */
    public static Query myListings() {
        return listings().orderByChild("ownerUID").equalTo(FirebaseAuth.getInstance().getUid());
    }

    /** Reads every listing in a database result, newest first. */
    public static List<Listing> toListings(DataSnapshot snapshot) {
        List<Listing> result = new ArrayList<>();
        for (DataSnapshot child : snapshot.getChildren()) {
            Listing listing = child.getValue(Listing.class);
            if (listing != null) {
                listing.id = child.getKey();
                result.add(listing);
            }
        }
        result.sort((first, second) -> Long.compare(second.createdAt, first.createdAt));
        return result;
    }

    private static DatabaseReference root() {
        return FirebaseDatabase.getInstance().getReference();
    }
}
