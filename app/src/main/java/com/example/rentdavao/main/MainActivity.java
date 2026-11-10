package com.example.rentdavao.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.fragment.app.Fragment;

import com.example.rentdavao.R;
import com.example.rentdavao.listing.ListingFormActivity;
import com.example.rentdavao.listing.MyListingsFragment;
import com.example.rentdavao.profile.ProfileFragment;
import com.example.rentdavao.util.EdgeToEdgeHelper;

/** Holds the floating navigation bar and swaps the screen behind it. See activity_main.xml. */
public class MainActivity extends BaseAuthActivity {

    private static final String STATE_TAB = "selectedTab";
    private static final int[] TABS = {
            R.id.nav_home, R.id.nav_browse, R.id.nav_listings, R.id.nav_profile};

    private int selectedTab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (isFinishing()) {
            return;
        }
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        EdgeToEdgeHelper.applyBottomInset(findViewById(R.id.main));

        for (int tab : TABS) {
            findViewById(tab).setOnClickListener(v -> selectTab(tab));
        }
        findViewById(R.id.addButton).setOnClickListener(
                v -> startActivity(new Intent(this, ListingFormActivity.class)));

        if (savedInstanceState == null) {
            selectTab(R.id.nav_home);
        } else {
            selectedTab = savedInstanceState.getInt(STATE_TAB);
            highlightSelectedTab();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB, selectedTab);
    }

    /** Lets a screen switch tabs, for example tapping the search bar on Home. */
    public void selectTab(int tab) {
        if (tab == selectedTab) {
            return;
        }
        selectedTab = tab;
        highlightSelectedTab();
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragmentFor(tab))
                .commit();
    }

    private void highlightSelectedTab() {
        for (int tab : TABS) {
            findViewById(tab).setSelected(tab == selectedTab);
        }
    }

    private Fragment fragmentFor(int tab) {
        if (tab == R.id.nav_browse) {
            return new BrowseFragment();
        }
        if (tab == R.id.nav_listings) {
            return new MyListingsFragment();
        }
        if (tab == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return new HomeFragment();
    }
}
