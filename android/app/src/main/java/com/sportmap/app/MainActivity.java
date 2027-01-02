package com.sportmap.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Lifecycle;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sportmap.app.footprint.FootprintsFragment;
import com.sportmap.app.game.AdventureFragment;
import com.sportmap.app.map.MapFragment;
import com.sportmap.app.profile.ProfileFragment;
import com.sportmap.app.social.SocialFragment;

/**
 * 主畫面：底部選單切換 5 個分頁。
 * Main screen: the bottom navigation switches between the five tabs.
 */
public class MainActivity extends AppCompatActivity {

    // 打開「冒險」分頁的哪一頁 / Which page of the adventure tab to open
    private static final String EXTRA_ADVENTURE = "adventure_section";

    private BottomNavigationView bottomNav;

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

        bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        // 再點一次目前分頁時不重新載入 / Tapping the current tab again does nothing
        bottomNav.setOnItemReselectedListener(item -> { });

        // 第一次打開時顯示地圖 / Show the map tab on first launch
        // 地圖本來就是預設選中的分頁，所以直接放上去（選同一頁不會觸發切換）
        // The map tab is already selected by default, so show it directly (reselecting does not switch)
        if (savedInstanceState == null) {
            showTab(R.id.nav_map);
            openFrom(getIntent());
        }
    }

    /** 從別的畫面回到「冒險」的某一頁，例如打卡完成後 / Returns to a page of the adventure tab, e.g. after a check-in */
    public static Intent adventure(Context context, int section) {
        return new Intent(context, MainActivity.class)
                .putExtra(EXTRA_ADVENTURE, section)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        openFrom(intent);
    }

    private void openFrom(Intent intent) {
        if (intent != null && intent.hasExtra(EXTRA_ADVENTURE)) {
            openAdventure(intent.getIntExtra(EXTRA_ADVENTURE, AdventureFragment.PAL));
        }
    }

    public void openTab(int itemId) {
        bottomNav.setSelectedItemId(itemId);
    }

    /** 打開「冒險」分頁的某一頁 / Opens a page of the adventure tab */
    public void openAdventure(int section) {
        openTab(R.id.nav_achievements);
        Fragment tab = getSupportFragmentManager().findFragmentByTag("tab_" + R.id.nav_achievements);
        if (tab instanceof AdventureFragment) {
            ((AdventureFragment) tab).open(section);
        }
    }

    // 依選單項目建立對應分頁 / Create the fragment for a menu item
    private Fragment createTab(int itemId) {
        if (itemId == R.id.nav_footprints) {
            return new FootprintsFragment();
        } else if (itemId == R.id.nav_achievements) {
            return new AdventureFragment();
        } else if (itemId == R.id.nav_social) {
            return new SocialFragment();
        } else if (itemId == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return new MapFragment();
    }

    /**
     * 切到某個分頁。開過的分頁先藏起來、不丟掉，切回來就不用整頁重建；藏起來的分頁停在 STARTED，
     * 再顯示時會跑 onResume，所以每次都要更新的資料請寫在 onResume。
     * Switches to a tab. Tabs opened before are hidden rather than thrown away, so coming back does not rebuild the whole
     * page. A hidden tab stays at STARTED and gets onResume when shown again; load data that must be fresh there.
     */
    private void showTab(int itemId) {
        String tag = "tab_" + itemId;
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction change = manager.beginTransaction()
                .setReorderingAllowed(true)
                .setCustomAnimations(R.anim.tab_in, 0);
        for (Fragment other : manager.getFragments()) {
            if (other.getId() == R.id.fragment_container && !tag.equals(other.getTag())) {
                change.hide(other).setMaxLifecycle(other, Lifecycle.State.STARTED);
            }
        }
        Fragment tab = manager.findFragmentByTag(tag);
        if (tab == null) {
            tab = createTab(itemId);
            change.add(R.id.fragment_container, tab, tag);
        } else {
            change.show(tab);
        }
        // 馬上完成，連續快點時才不會重複建立同一頁 / Finish at once so quick taps never create the same tab twice
        change.setMaxLifecycle(tab, Lifecycle.State.RESUMED).commitNow();
    }
}
