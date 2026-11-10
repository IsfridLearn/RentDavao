package com.example.rentdavao.listing;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rentdavao.R;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.example.rentdavao.model.Listing;
import com.example.rentdavao.util.FirebaseRefs;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

/** The My Listings tab: shows only this user's listings. Connected to fragment_my_listings.xml. */
public class MyListingsFragment extends Fragment implements MyListingAdapter.Actions {

    private static final String TAG = "MyListingsFragment";

    private MyListingAdapter adapter;
    private View emptyText;
    private Query query;

    /** Runs every time the database changes, so the list always matches Firebase. */
    private final ValueEventListener listener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            List<Listing> listings = FirebaseRefs.toListings(snapshot);
            adapter.setListings(listings);
            emptyText.setVisibility(listings.isEmpty() ? View.VISIBLE : View.GONE);
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
            Log.w(TAG, "Could not load listings", error.toException());
            Toast.makeText(requireContext(), R.string.error_listings_load,
                    Toast.LENGTH_LONG).show();
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_listings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        EdgeToEdgeHelper.padBelowStatusBar(view);
        emptyText = view.findViewById(R.id.emptyText);
        RecyclerView recycler = view.findViewById(R.id.listingsRecycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new MyListingAdapter(this);
        recycler.setAdapter(adapter);
        query = FirebaseRefs.myListings();
    }

    @Override
    public void onStart() {
        super.onStart();
        query.addValueEventListener(listener);
    }

    @Override
    public void onStop() {
        query.removeEventListener(listener);
        super.onStop();
    }

    @Override
    public void onEdit(Listing listing) {
        Intent intent = new Intent(requireContext(), ListingFormActivity.class);
        intent.putExtra(ListingFormActivity.EXTRA_LISTING_ID, listing.id);
        startActivity(intent);
    }

    @Override
    public void onDelete(Listing listing) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, listing.title))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> delete(listing))
                .show();
    }

    private void delete(Listing listing) {
        FirebaseRefs.listings().child(listing.id).removeValue().addOnFailureListener(e -> {
            Log.w(TAG, "Could not delete the listing", e);
            if (isAdded()) {
                Toast.makeText(requireContext(), R.string.error_listing_delete,
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
