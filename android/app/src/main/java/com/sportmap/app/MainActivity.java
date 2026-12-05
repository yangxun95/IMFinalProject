package com.sportmap.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sportmap.app.footprint.FootprintsFragment;
import com.sportmap.app.gamification.AchievementsFragment;
import com.sportmap.app.map.MapFragment;
import com.sportmap.app.profile.ProfileFragment;
import com.sportmap.app.social.SocialFragment;

/**
 * 主畫面：底部選單切換 5 個分頁。
 * Main screen: the bottom navigation switches between the five tabs.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            showTab(createTab(item.getItemId()));
            return true;
        });

        // 第一次打開時顯示地圖 / Show the map tab on first launch
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_map);
        }
    }

    // 依選單項目建立對應分頁 / Create the fragment for a menu item
    private Fragment createTab(int itemId) {
        if (itemId == R.id.nav_footprints) {
            return new FootprintsFragment();
        } else if (itemId == R.id.nav_achievements) {
            return new AchievementsFragment();
        } else if (itemId == R.id.nav_social) {
            return new SocialFragment();
        } else if (itemId == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return new MapFragment();
    }

    // 把分頁放進畫面 / Put the fragment on screen
    private void showTab(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
