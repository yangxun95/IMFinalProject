package com.sportmap.app.trip;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.tabs.TabLayout;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.BaseActivity;
import com.sportmap.app.event.EventsFragment;

/**
 * 行程與賽事（從地圖首頁的「行程」按鈕進來）：「我的行程」（工作包 I）、「賽事日曆」（工作包 J）。
 * Trips and events (opened from the map's "行程" button): "My trips" (package I) and "Event calendar" (package J).
 */
public class TripsActivity extends BaseActivity {

    public static final String EXTRA_TAB = "tab";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trips);
        TabLayout tabs = findViewById(R.id.trip_tabs);
        tabs.addTab(tabs.newTab().setText("我的行程"));
        tabs.addTab(tabs.newTab().setText("賽事日曆"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                show(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        int start = getIntent().getIntExtra(EXTRA_TAB, 0);
        if (start == 1) {
            tabs.getTabAt(1).select();
        } else if (savedInstanceState == null) {
            show(0);
        }
    }

    private void show(int position) {
        Fragment child = position == 0 ? new TripListFragment() : new EventsFragment();
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.trip_container, child)
                .commit();
    }
}
