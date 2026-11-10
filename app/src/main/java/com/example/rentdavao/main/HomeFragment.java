package com.example.rentdavao.main;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.rentdavao.R;
import com.example.rentdavao.listing.FeaturedAdapter;
import com.example.rentdavao.listing.ListingAdapter;
import com.example.rentdavao.listing.ListingDetailsActivity;
import com.example.rentdavao.listing.ListingFormActivity;
import com.example.rentdavao.model.Listing;
import com.example.rentdavao.util.Categories;
import com.example.rentdavao.util.CategoryChips;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.example.rentdavao.util.FirebaseRefs;
import com.example.rentdavao.util.Skeleton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The Home tab: greeting, search, categories, featured rentals and more. See fragment_home.xml. */
public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";
    private static final int GRID_COLUMNS = 2;
    private static final int FEATURED_COUNT = 3;
    private static final int PEEK_DP = 44;
    private static final int SIDE_DP = 20;

    private final List<Listing> allListings = new ArrayList<>();
    private String selectedCategory = Categories.ALL;
    private ListingAdapter adapter;
    private FeaturedAdapter featuredAdapter;
    private ViewPager2 featuredPager;
    private RecyclerView featuredRecycler;
    private View listBanner;
    private View gridHeader;
    private View emptyText;
    private View skeleton;
    private DatabaseReference listingsRef;

    /** Runs every time the database changes, so new listings appear by themselves. */
    private final ValueEventListener listener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            Skeleton.hide(skeleton);
            allListings.clear();
            allListings.addAll(FirebaseRefs.toListings(snapshot));
            showSelectedCategory();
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
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        EdgeToEdgeHelper.padBelowStatusBar(view.findViewById(R.id.header));
        emptyText = view.findViewById(R.id.emptyText);
        skeleton = view.findViewById(R.id.skeleton);
        listBanner = view.findViewById(R.id.listBanner);
        gridHeader = view.findViewById(R.id.gridHeader);
        Skeleton.show(skeleton);

        RecyclerView recycler = view.findViewById(R.id.listingsRecycler);
        recycler.setLayoutManager(new GridLayoutManager(requireContext(), GRID_COLUMNS));
        adapter = new ListingAdapter(this::openDetails);
        recycler.setAdapter(adapter);

        featuredAdapter = new FeaturedAdapter(this::openDetails);
        featuredPager = view.findViewById(R.id.featuredPager);
        featuredPager.setAdapter(featuredAdapter);
        featuredPager.setOffscreenPageLimit(1);
        featuredRecycler = (RecyclerView) featuredPager.getChildAt(0);
        featuredRecycler.setClipToPadding(false);
        featuredRecycler.setOverScrollMode(View.OVER_SCROLL_NEVER);

        View.OnClickListener openBrowse =
                v -> ((MainActivity) requireActivity()).selectTab(R.id.nav_browse);
        view.findViewById(R.id.searchBar).setOnClickListener(openBrowse);
        view.findViewById(R.id.filterButton).setOnClickListener(openBrowse);
        view.findViewById(R.id.seeAll).setOnClickListener(openBrowse);
        listBanner.setOnClickListener(
                v -> startActivity(new Intent(requireContext(), ListingFormActivity.class)));

        CategoryChips.populate(view.findViewById(R.id.categoryChips), category -> {
            selectedCategory = category;
            showSelectedCategory();
        });
        loadName(view.findViewById(R.id.greeting), view.findViewById(R.id.avatar));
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

    private void openDetails(Listing listing) {
        startActivity(new Intent(requireContext(), ListingDetailsActivity.class)
                .putExtra(ListingDetailsActivity.EXTRA_LISTING_ID, listing.id));
    }

    /** On "All", the newest rentals go in the carousel and the rest in the grid below it. */
    private void showSelectedCategory() {
        boolean showingAll = Categories.ALL.equals(selectedCategory);
        List<Listing> shown = new ArrayList<>();
        for (Listing listing : allListings) {
            if (listing.availability && (showingAll || selectedCategory.equals(listing.category))) {
                shown.add(listing);
            }
        }

        int featuredCount = showingAll ? Math.min(FEATURED_COUNT, shown.size()) : 0;
        List<Listing> grid = shown.subList(featuredCount, shown.size());

        showFeatured(shown.subList(0, featuredCount));
        adapter.setListings(new ArrayList<>(grid));
        listBanner.setVisibility(showingAll && !shown.isEmpty() ? View.VISIBLE : View.GONE);
        gridHeader.setVisibility(grid.isEmpty() ? View.GONE : View.VISIBLE);
        emptyText.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showFeatured(List<Listing> featured) {
        float density = getResources().getDisplayMetrics().density;
        int endPadding = (int) ((featured.size() > 1 ? PEEK_DP : SIDE_DP) * density);
        featuredRecycler.setPadding((int) (SIDE_DP * density), 0, endPadding, 0);
        featuredAdapter.setListings(featured);
        featuredPager.setVisibility(featured.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void loadName(TextView greeting, TextView avatar) {
        FirebaseRefs.currentUser().child("fullName").get().addOnSuccessListener(snapshot -> {
            String fullName = snapshot.getValue(String.class);
            if (isAdded() && fullName != null && !fullName.isEmpty()) {
                String firstName = fullName.split(" ")[0];
                String initial = firstName.substring(0, 1).toUpperCase(Locale.getDefault());
                greeting.setText(getString(R.string.greeting_hi,
                        initial + firstName.substring(1)));
                avatar.setText(initial);
            }
        });
    }
}
