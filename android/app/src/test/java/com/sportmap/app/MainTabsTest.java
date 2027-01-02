package com.sportmap.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.view.View;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sportmap.app.common.network.Session;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * 底部分頁：開過的分頁留著（切換才順），但切回來時資料要更新。
 * Bottom tabs: opened tabs are kept so switching is quick, yet their data refreshes when shown again.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class MainTabsTest {

    private static final int[] TABS =
            {R.id.nav_map, R.id.nav_footprints, R.id.nav_achievements, R.id.nav_social, R.id.nav_profile};

    private FakeBackend backend;

    @After
    public void tearDown() {
        FakeBackend.stop();
        Session.clear();
    }

    @Test
    public void openedTabsAreKeptAndOnlyOneShows() {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        View[] first = new View[TABS.length];
        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < TABS.length; i++) {
                open(activity, TABS[i]);
                View now = tab(activity, TABS[i]).requireView();
                if (round == 0) {
                    first[i] = now;
                }
                assertSame(first[i], now);      // 沒有重建 / Not rebuilt
                assertOnlyVisible(activity, TABS[i]);
            }
        }
    }

    // 轉螢幕後還是同一頁，也不會多出重複的分頁 / After rotation the same tab shows and none is duplicated
    @Test
    public void rotationKeepsTheTab() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        open(controller.get(), R.id.nav_social);
        controller.recreate();
        MainActivity activity = controller.get();
        assertOnlyVisible(activity, R.id.nav_social);
        open(activity, R.id.nav_map);
        assertOnlyVisible(activity, R.id.nav_map);
        assertEquals(2, activity.getSupportFragmentManager().getFragments().size());
    }

    // 每次切回來都重新問後端，藏起來的分頁不會 / Each return asks the backend again; hidden tabs do not
    @Test
    public void returningToATabRefreshesIt() {
        backend = FakeBackend.start(1);
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        activity.openAdventure(com.sportmap.app.game.AdventureFragment.BADGES);
        ShadowLooper.idleMainLooper();
        assertEquals(1, count("GET /api/achievements"));
        open(activity, R.id.nav_profile);
        assertEquals(1, count("GET /api/achievements"));
        open(activity, R.id.nav_achievements);
        assertEquals(2, count("GET /api/achievements"));
    }

    private int count(String request) {
        int n = 0;
        for (String r : backend.requests) {
            n += r.equals(request) ? 1 : 0;
        }
        return n;
    }

    private static void open(MainActivity activity, int id) {
        ((BottomNavigationView) activity.findViewById(R.id.bottom_nav)).setSelectedItemId(id);
        ShadowLooper.idleMainLooper();
    }

    private static Fragment tab(MainActivity activity, int id) {
        Fragment f = activity.getSupportFragmentManager().findFragmentByTag("tab_" + id);
        assertNotNull(f);
        return f;
    }

    private static void assertOnlyVisible(MainActivity activity, int id) {
        for (Fragment f : activity.getSupportFragmentManager().getFragments()) {
            boolean current = ("tab_" + id).equals(f.getTag());
            assertEquals(current ? View.VISIBLE : View.GONE, f.requireView().getVisibility());
            assertEquals(current, f.getLifecycle().getCurrentState() == Lifecycle.State.RESUMED);
        }
        assertFalse(tab(activity, id).isHidden());
        assertTrue(tab(activity, id).isResumed());
    }
}
