package com.imfinal.outdoormap;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.imfinal.outdoormap.feature.achievement.AchievementFragment;
import com.imfinal.outdoormap.feature.checkin.CheckInFragment;
import com.imfinal.outdoormap.feature.map.MapFragment;
import com.imfinal.outdoormap.feature.profile.ProfileFragment;
import com.imfinal.outdoormap.feature.social.SocialFragment;

/**
 * 【共用】App 外框：上方標題列 + 中間內容 + 下方五個分頁。
 * 每個分頁是一個 Fragment，由各自的負責人開發。這個檔案修改前請先在群組討論。
 *
 * [SHARED] App shell: top title bar + content area + five bottom tabs.
 * Each tab is a Fragment owned by one teammate. Discuss in the group before editing this file.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 避開手機上方狀態列和下方導覽列（Android 15 起畫面會延伸到邊緣）
        // Keep content clear of the status and navigation bars (Android 15+ draws edge to edge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        MaterialToolbar toolbar = findViewById(R.id.main_toolbar);
        BottomNavigationView nav = findViewById(R.id.main_bottom_nav);

        // 點下方分頁 → 換成對應的畫面 / Tap a bottom tab → show its screen
        nav.setOnItemSelectedListener(item -> {
            showPage(item.getItemId());
            toolbar.setTitle(item.getTitle());
            return true;
        });

        // 第一次開啟時顯示「地圖」/ Show "Map" on first launch
        if (savedInstanceState == null) {
            showPage(R.id.nav_map);
        }
        toolbar.setTitle(nav.getMenu().findItem(nav.getSelectedItemId()).getTitle());
    }

    /** 依分頁 ID 換畫面 / Swap the content for a tab ID */
    private void showPage(int tabId) {
        Fragment page;
        if (tabId == R.id.nav_map) {
            page = new MapFragment();
        } else if (tabId == R.id.nav_checkin) {
            page = new CheckInFragment();
        } else if (tabId == R.id.nav_achievement) {
            page = new AchievementFragment();
        } else if (tabId == R.id.nav_social) {
            page = new SocialFragment();
        } else {
            page = new ProfileFragment();
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.main_container, page)
                .commit();
    }
}
