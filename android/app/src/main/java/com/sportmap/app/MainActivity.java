package com.sportmap.app;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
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

        // Android 15 起 App 會畫滿整個螢幕，要讓出上方狀態列和下方導覽列的空間，
        // 否則標題會貼到狀態列、底部選單會被系統導覽列蓋住。
        // From Android 15 apps draw edge to edge; pad for the status and navigation bars
        // so the title is not under the status bar and the bottom nav is not covered.
        View root = findViewById(R.id.main_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            showTab(createTab(item.getItemId()));
            return true;
        });
        // 再點一次目前分頁時不重新載入 / Tapping the current tab again does nothing
        bottomNav.setOnItemReselectedListener(item -> { });

        // 第一次打開時顯示地圖 / Show the map tab on first launch
        // 地圖本來就是預設選中的分頁，所以直接放上去（選同一頁不會觸發切換）
        // The map tab is already selected by default, so show it directly (reselecting does not switch)
        if (savedInstanceState == null) {
            showTab(new MapFragment());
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
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
