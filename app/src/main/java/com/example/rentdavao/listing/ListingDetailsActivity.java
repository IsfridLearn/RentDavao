package com.example.rentdavao.listing;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;

import com.example.rentdavao.R;
import com.example.rentdavao.main.BaseAuthActivity;
import com.example.rentdavao.model.Listing;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.example.rentdavao.util.Favorites;
import com.example.rentdavao.util.FirebaseRefs;
import com.example.rentdavao.util.ImageCompressor;
import com.example.rentdavao.util.PriceText;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Locale;

/** Shows one listing and who owns it. Connected to activity_listing_details.xml. */
public class ListingDetailsActivity extends BaseAuthActivity {

    public static final String EXTRA_LISTING_ID = "listingId";

    private String listingId;
    private ImageView photo;
    private TextView titleText;
    private TextView priceText;
    private TextView locationText;
    private TextView availabilityText;
    private TextView categoryText;
    private TextView descriptionText;
    private TextView ownerAvatar;
    private TextView ownerName;
    private MaterialButton actionButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (isFinishing()) {
            return;
        }
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listing_details);
        EdgeToEdgeHelper.applyBottomInset(findViewById(R.id.main));

        listingId = getIntent().getStringExtra(EXTRA_LISTING_ID);
        photo = findViewById(R.id.photo);
        titleText = findViewById(R.id.titleText);
        priceText = findViewById(R.id.priceText);
        locationText = findViewById(R.id.locationText);
        availabilityText = findViewById(R.id.availabilityText);
        categoryText = findViewById(R.id.categoryText);
        descriptionText = findViewById(R.id.descriptionText);
        ownerAvatar = findViewById(R.id.ownerAvatar);
        ownerName = findViewById(R.id.ownerName);
        actionButton = findViewById(R.id.actionButton);

        View backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());
        EdgeToEdgeHelper.placeBelowStatusBar(backButton,
                getResources().getDimensionPixelSize(R.dimen.back_button_gap));

        ImageButton favoriteButton = findViewById(R.id.favoriteButton);
        EdgeToEdgeHelper.placeBelowStatusBar(favoriteButton,
                getResources().getDimensionPixelSize(R.dimen.back_button_gap));
        showFavorite(favoriteButton, Favorites.contains(this, listingId));
        favoriteButton.setOnClickListener(
                v -> showFavorite(favoriteButton, Favorites.toggle(this, listingId)));
    }

    private void showFavorite(ImageButton button, boolean isFavorite) {
        button.setImageResource(
                isFavorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        button.setContentDescription(getString(
                isFavorite ? R.string.remove_favorite : R.string.add_favorite));
    }

    /** Loads here rather than onCreate so edits show after returning from the form. */
    @Override
    protected void onStart() {
        super.onStart();
        if (isFinishing()) {
            return;
        }
        FirebaseRefs.listings().child(listingId).get().addOnCompleteListener(this, task -> {
            Listing listing = task.isSuccessful() ? task.getResult().getValue(Listing.class) : null;
            if (listing == null) {
                Toast.makeText(this, R.string.error_listing_load, Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            show(listing);
        });
    }

    private void show(Listing listing) {
        photo.setImageBitmap(ImageCompressor.decode(listing.imageData));
        titleText.setText(listing.title);
        priceText.setText(PriceText.format(this, listing.price, listing.rentalPeriod));
        locationText.setText(listing.location);
        availabilityText.setText(listing.availability
                ? R.string.status_available : R.string.status_rented);
        categoryText.setText(listing.category);
        descriptionText.setText(listing.description);
        loadOwner(listing.ownerUID);
        setUpActionButton(listing);
    }

    private void loadOwner(String ownerUID) {
        FirebaseRefs.publicProfile(ownerUID).child("fullName").get()
                .addOnSuccessListener(this, snapshot -> {
                    String name = snapshot.getValue(String.class);
                    if (name != null && !name.isEmpty()) {
                        ownerName.setText(name);
                        ownerAvatar.setText(
                                name.substring(0, 1).toUpperCase(Locale.getDefault()));
                    }
                });
    }

    /** Owners get an Edit button. Everyone else can call the owner, if a number was given. */
    private void setUpActionButton(Listing listing) {
        actionButton.setVisibility(View.VISIBLE);
        actionButton.setEnabled(true);
        if (FirebaseAuth.getInstance().getUid().equals(listing.ownerUID)) {
            actionButton.setText(R.string.edit_listing);
            actionButton.setOnClickListener(v -> startActivity(
                    new Intent(this, ListingFormActivity.class)
                            .putExtra(ListingFormActivity.EXTRA_LISTING_ID, listingId)));
        } else if (listing.contactNumber != null && !listing.contactNumber.isEmpty()) {
            actionButton.setText(R.string.action_call_owner);
            actionButton.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:" + listing.contactNumber))));
        } else {
            actionButton.setText(R.string.no_contact_number);
            actionButton.setEnabled(false);
        }
    }
}
