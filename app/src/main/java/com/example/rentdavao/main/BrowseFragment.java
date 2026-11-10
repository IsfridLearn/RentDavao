package com.example.rentdavao.main;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rentdavao.R;
import com.example.rentdavao.listing.ListingAdapter;
import com.example.rentdavao.listing.ListingDetailsActivity;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.example.rentdavao.model.Listing;
import com.example.rentdavao.util.Categories;
import com.example.rentdavao.util.CategoryChips;
import com.example.rentdavao.util.FirebaseRefs;
import com.example.rentdavao.util.Skeleton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The Browse tab: search by words and filter by category. Connected to fragment_browse.xml. */
public class BrowseFragment extends Fragment {

    private static final String TAG = "BrowseFragment";
    private static final int GRID_COLUMNS = 2;

    private final List<Listing> allListings = new ArrayList<>();
    private String selectedCategory = Categories.ALL;
    private String searchWords = "";
    private ListingAdapter adapter;
    private View emptyText;
    private View skeleton;
    private DatabaseReference listingsRef;

    private final ValueEventListener listener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            Skeleton.hide(skeleton);
            allListings.clear();
            allListings.addAll(FirebaseRefs.toListings(snapshot));
            showMatches();
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
            Skeleton.hide(skeleton);
            Log.w(TAG, "Could not load listings", error.toException());
            Toast.makeText(requireContext(), R.string.error_listings_load,
                    Toast.LENGTH_LONG).show();
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_browse, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        EdgeToEdgeHelper.padBelowStatusBar(view);
        emptyText = view.findViewById(R.id.emptyText);
        skeleton = view.findViewById(R.id.skeleton);
        Skeleton.show(skeleton);

        RecyclerView recycler = view.findViewById(R.id.listingsRecycler);
        recycler.setLayoutManager(new GridLayoutManager(requireContext(), GRID_COLUMNS));
        adapter = new ListingAdapter(listing -> startActivity(
                new Intent(requireContext(), ListingDetailsActivity.class)
                        .putExtra(ListingDetailsActivity.EXTRA_LISTING_ID, listing.id)));
        recycler.setAdapter(adapter);

        CategoryChips.populate(view.findViewById(R.id.categoryChips), category -> {
            selectedCategory = category;
            showMatches();
        });

        TextInputLayout searchLayout = view.findViewById(R.id.searchLayout);
        searchLayout.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                searchWords = text.toString().trim().toLowerCase(Locale.getDefault());
                showMatches();
            }
        });

        listingsRef = FirebaseRefs.listings();
    }

    @Override
    public void onStart() {
        super.onStart();
        listingsRef.addValueEventListener(listener);
    }

    @Override
    public void onStop() {
        listingsRef.removeEventListener(listener);
        super.onStop();
    }

    /** Realtime Database can't search inside text, so the matching happens here on the phone. */
    private void showMatches() {
        List<Listing> matches = new ArrayList<>();
        for (Listing listing : allListings) {
            boolean inCategory = Categories.ALL.equals(selectedCategory)
                    || selectedCategory.equals(listing.category);
            if (listing.availability && inCategory && matchesSearch(listing)) {
                matches.add(listing);
            }
        }
        adapter.setListings(matches);
        emptyText.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private boolean matchesSearch(Listing listing) {
        String searchable = (listing.title + " " + listing.description + " " + listing.location
                + " " + listing.category).toLowerCase(Locale.getDefault());
        return searchable.contains(searchWords);
    }
}
