package com.example.rentdavao.listing;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.rentdavao.R;
import com.example.rentdavao.main.BaseAuthActivity;
import com.example.rentdavao.model.Listing;
import com.example.rentdavao.util.Categories;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.example.rentdavao.util.FirebaseRefs;
import com.example.rentdavao.util.ImageCompressor;
import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ServerValue;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * One form for both adding (Create) and editing (Update) a listing. If EXTRA_LISTING_ID is passed
 * it edits that listing, otherwise it creates a new one. Connected to activity_listing_form.xml.
 */
public class ListingFormActivity extends BaseAuthActivity {

    public static final String EXTRA_LISTING_ID = "listingId";

    private static final String TAG = "ListingFormActivity";
    private static final List<String> PERIODS = Arrays.asList("hour", "day", "week", "month");

    private final ActivityResultLauncher<PickVisualMediaRequest> photoPicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    compressPhoto(uri);
                }
            });

    private String listingId;
    private String imageData;

    private ImageView photo;
    private TextView photoHint;
    private TextInputLayout titleLayout;
    private TextInputLayout descriptionLayout;
    private TextInputLayout categoryLayout;
    private AutoCompleteTextView categoryInput;
    private TextInputLayout priceLayout;
    private TextInputLayout periodLayout;
    private AutoCompleteTextView periodInput;
    private TextInputLayout locationLayout;
    private TextInputLayout contactLayout;
    private MaterialSwitch availableSwitch;
    private MaterialButton saveButton;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (isFinishing()) {
            return;
        }
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listing_form);
        EdgeToEdgeHelper.applyInsets(findViewById(R.id.main));

        photo = findViewById(R.id.photo);
        photoHint = findViewById(R.id.photoHint);
        titleLayout = findViewById(R.id.titleLayout);
        descriptionLayout = findViewById(R.id.descriptionLayout);
        categoryLayout = findViewById(R.id.categoryLayout);
        categoryInput = findViewById(R.id.categoryInput);
        priceLayout = findViewById(R.id.priceLayout);
        periodLayout = findViewById(R.id.periodLayout);
        periodInput = findViewById(R.id.periodInput);
        locationLayout = findViewById(R.id.locationLayout);
        contactLayout = findViewById(R.id.contactLayout);
        availableSwitch = findViewById(R.id.availableSwitch);
        saveButton = findViewById(R.id.saveButton);
        progress = findViewById(R.id.progress);

        categoryInput.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, Categories.NAMES));
        periodInput.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, PERIODS));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        findViewById(R.id.photoArea).setOnClickListener(v -> photoPicker.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        saveButton.setOnClickListener(v -> save());

        listingId = getIntent().getStringExtra(EXTRA_LISTING_ID);
        if (listingId != null) {
            toolbar.setTitle(R.string.edit_listing);
            saveButton.setText(R.string.action_save);
            loadListing();
        } else {
            prefillContactNumber();
        }
    }

    private void prefillContactNumber() {
        FirebaseRefs.currentUser().child("phoneNumber").get()
                .addOnSuccessListener(this, snapshot ->
                        contactLayout.getEditText().setText(snapshot.getValue(String.class)));
    }

    private void loadListing() {
        setLoading(true);
        FirebaseRefs.listings().child(listingId).get().addOnCompleteListener(this, task -> {
            setLoading(false);
            Listing listing = task.isSuccessful() ? task.getResult().getValue(Listing.class) : null;
            if (listing == null) {
                Toast.makeText(this, R.string.error_listing_load, Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            titleLayout.getEditText().setText(listing.title);
            descriptionLayout.getEditText().setText(listing.description);
            categoryInput.setText(listing.category, false);
            priceLayout.getEditText().setText(
                    String.format(Locale.US, "%.2f", listing.price));
            periodInput.setText(listing.rentalPeriod, false);
            locationLayout.getEditText().setText(listing.location);
            contactLayout.getEditText().setText(listing.contactNumber);
            availableSwitch.setChecked(listing.availability);
            showPhoto(listing.imageData);
        });
    }

    private void compressPhoto(Uri uri) {
        setLoading(true);
        new Thread(() -> {
            String compressed = null;
            try {
                compressed = ImageCompressor.compressToBase64(getContentResolver(), uri);
            } catch (IOException e) {
                Log.w(TAG, "Could not read the chosen photo", e);
            }
            String result = compressed;
            runOnUiThread(() -> {
                if (isDestroyed()) {
                    return;
                }
                setLoading(false);
                if (result != null) {
                    showPhoto(result);
                } else {
                    Toast.makeText(this, R.string.error_photo, Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private void showPhoto(String base64) {
        imageData = base64;
        photo.setImageBitmap(ImageCompressor.decode(base64));
        photoHint.setVisibility(base64 == null ? View.VISIBLE : View.GONE);
    }

    private void save() {
        String title = textOf(titleLayout).trim();
        String description = textOf(descriptionLayout).trim();
        String category = categoryInput.getText().toString();
        String period = periodInput.getText().toString();
        String location = textOf(locationLayout).trim();
        String contact = textOf(contactLayout).trim();
        double price = parsePrice(textOf(priceLayout));

        titleLayout.setError(null);
        descriptionLayout.setError(null);
        categoryLayout.setError(null);
        priceLayout.setError(null);
        periodLayout.setError(null);
        locationLayout.setError(null);

        if (imageData == null) {
            Toast.makeText(this, R.string.error_photo_required, Toast.LENGTH_LONG).show();
            return;
        }
        if (title.isEmpty()) {
            titleLayout.setError(getString(R.string.error_required));
            return;
        }
        if (description.isEmpty()) {
            descriptionLayout.setError(getString(R.string.error_required));
            return;
        }
        if (category.isEmpty()) {
            categoryLayout.setError(getString(R.string.error_required));
            return;
        }
        if (price <= 0) {
            priceLayout.setError(getString(R.string.error_price));
            return;
        }
        if (period.isEmpty()) {
            periodLayout.setError(getString(R.string.error_required));
            return;
        }
        if (location.isEmpty()) {
            locationLayout.setError(getString(R.string.error_required));
            return;
        }

        Map<String, Object> values = new HashMap<>();
        values.put("title", title);
        values.put("description", description);
        values.put("category", category);
        values.put("price", price);
        values.put("rentalPeriod", period);
        values.put("location", location);
        values.put("contactNumber", contact);
        values.put("imageData", imageData);
        values.put("availability", availableSwitch.isChecked());
        values.put("updatedAt", ServerValue.TIMESTAMP);

        setLoading(true);
        Task<Void> task;
        if (listingId != null) {
            task = FirebaseRefs.listings().child(listingId).updateChildren(values);
        } else {
            values.put("ownerUID", FirebaseAuth.getInstance().getUid());
            values.put("createdAt", ServerValue.TIMESTAMP);
            DatabaseReference newListing = FirebaseRefs.listings().push();
            task = newListing.setValue(values);
        }
        task.addOnCompleteListener(this, result -> {
            if (result.isSuccessful()) {
                finish();
            } else {
                setLoading(false);
                Log.w(TAG, "Could not save the listing", result.getException());
                Toast.makeText(this, R.string.error_listing_save, Toast.LENGTH_LONG).show();
            }
        });
    }

    private double parsePrice(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String textOf(TextInputLayout layout) {
        return layout.getEditText().getText().toString();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        saveButton.setEnabled(!loading);
    }
}
