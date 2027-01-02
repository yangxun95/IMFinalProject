package com.sportmap.app.gamification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import com.sportmap.app.FakeBackend;
import com.sportmap.app.MainActivity;
import com.sportmap.app.R;
import com.sportmap.app.map.BadgeMapActivity;
import com.sportmap.app.social.AddFriendActivity;
import com.sportmap.app.social.FriendBadgesActivity;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

/**
 * 成就的好友分頁：有後端時比較真的徽章，沒有後端時是標示過的示範資料。
 * The friends tab of the achievements screen: real badges with a backend, labeled demo data without one.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class AchievementsFriendsTest {

    private static final String FRIENDS = "[" + friend("zhe_run", "阿哲") + "," + friend("mei_sea", "小美") + ","
            + friend("bear_hike", "大熊") + ",{\"name\":\"小安\",\"avatarColor\":\"#5E6658\",\"username\":null,\"hasAccount\":false}]";

    @After
    public void stop() {
        FakeBackend.stop();
    }

    private static String friend(String username, String name) {
        return "{\"name\":\"" + name + "\",\"avatarColor\":\"#8E5BB5\",\"username\":\"" + username + "\",\"hasAccount\":true}";
    }

    private static String badge(String code, String name, int current, int target, boolean earned) {
        return "{\"code\":\"" + code + "\",\"name\":\"" + name + "\",\"description\":\"說明\",\"rarityLabel\":\"稀有\",\"icon\":\"star\","
                + "\"current\":" + current + ",\"target\":" + target + ",\"earned\":" + earned + ",\"unit\":\"個地點\",\"unlockedAt\":"
                + (earned ? "\"2026-10-16T08:00:00\"" : "null") + "}";
    }

    private static String achievements(int earned, String... badges) {
        return "{\"earned\":" + earned + ",\"total\":18,\"badges\":[" + String.join(",", badges) + "]}";
    }

    // 我 1 枚、阿哲 2 枚、小美 1 枚、大熊不公開 / Me 1, 阿哲 2, 小美 1, 大熊 private
    private static FakeBackend backend() {
        return FakeBackend.start(1)
                .on("GET /api/achievements", achievements(1, badge("FIRST_LIGHT", "初次點亮", 1, 1, true),
                        badge("NORTH_MASTER", "北部制霸", 9, 10, false), badge("EAST_COAST", "後山旅人", 3, 5, false)))
                .on("GET /api/friends", FRIENDS)
                .on("GET /api/friends/requests", "{\"received\":[{\"id\":7,\"username\":\"ade_bike\"}],\"sent\":[]}")
                .on("GET /api/users/zhe_run/achievements", achievements(2, badge("FIRST_LIGHT", "初次點亮", 1, 1, true),
                        badge("NORTH_MASTER", "北部制霸", 10, 10, true)))
                .on("GET /api/users/mei_sea/achievements", achievements(1, badge("FIRST_LIGHT", "初次點亮", 1, 1, true)))
                .fail("GET /api/users/bear_hike/achievements", 403, "{\"code\":\"BADGES_PRIVATE\",\"message\":\"對方沒有公開徽章\"}");
    }

    private static ActivityController<MainActivity> openAchievements() {
        ActivityController<MainActivity> c = Robolectric.buildActivity(MainActivity.class).setup();
        ((BottomNavigationView) c.get().findViewById(R.id.bottom_nav)).setSelectedItemId(R.id.nav_achievements);
        ShadowLooper.idleMainLooper();
        return c;
    }

    private static View openFriendsTab(MainActivity a) {
        ((TabLayout) a.findViewById(R.id.tabs)).getTabAt(3).select();
        ShadowLooper.idleMainLooper();
        return a.findViewById(R.id.content);
    }

    private static String allText(View v) {
        if (v.getVisibility() != View.VISIBLE) {
            return "";
        }
        StringBuilder s = new StringBuilder();
        if (v instanceof TextView) {
            s.append(((TextView) v).getText()).append('\n');
        }
        if (v instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
                s.append(allText(((ViewGroup) v).getChildAt(i)));
            }
        }
        return s.toString();
    }

    @Test
    public void comparesMyBadgesWithFriends() {
        backend();
        MainActivity a = openAchievements().get();
        assertTrue(allText(a.findViewById(R.id.content)).contains("有頭像的徽章"));
        assertEquals("1", ((TextView) a.findViewById(R.id.text_invite_count)).getText().toString());

        View content = openFriendsTab(a);
        assertFalse(allText(content).contains("示範資料"));
        // 只列朋友有、我沒有的 / Only badges a friend has and I lack
        String missing = allText(content.findViewWithTag("missing_badge_NORTH_MASTER"));
        assertTrue(missing, missing.contains("你 9 / 10，還差 1 個地點"));
        assertNull(content.findViewWithTag("missing_badge_EAST_COAST"));
        assertNull(content.findViewWithTag("missing_badge_FIRST_LIGHT"));

        String zhe = allText(content.findViewWithTag("badge_rank_zhe_run"));
        assertTrue(zhe, zhe.startsWith("1\n"));
        assertTrue(zhe, zhe.contains("2 枚") && zhe.contains("有 1 枚你還沒有"));
        assertTrue(allText(content.findViewWithTag("badge_rank_me")).startsWith("2\n"));
        assertTrue(allText(content.findViewWithTag("badge_rank_mei_sea")).contains("你全部都有了"));
        String bear = allText(content.findViewWithTag("badge_rank_bear_hike"));
        assertTrue(bear, bear.contains("沒有公開徽章"));
        assertFalse(bear, bear.contains("枚"));
        assertFalse(allText(content).contains("小安"));   // 沒有帳號 / no account
    }

    @Test
    public void tapsOpenTheExistingScreens() {
        backend();
        MainActivity a = openAchievements().get();
        View content = openFriendsTab(a);

        content.findViewWithTag("badge_rank_bear_hike").performClick();
        Intent friend = Shadows.shadowOf(a).getNextStartedActivity();
        assertEquals(FriendBadgesActivity.class.getName(), friend.getComponent().getClassName());
        assertEquals("bear_hike", friend.getStringExtra(FriendBadgesActivity.EXTRA_USERNAME));
        assertEquals("大熊", friend.getStringExtra(FriendBadgesActivity.EXTRA_NAME));

        content.findViewWithTag("friends_tab_add").performClick();
        assertEquals(AddFriendActivity.class.getName(), Shadows.shadowOf(a).getNextStartedActivity().getComponent().getClassName());
        a.findViewById(R.id.btn_achievements_add_friend).performClick();
        assertEquals(AddFriendActivity.class.getName(), Shadows.shadowOf(a).getNextStartedActivity().getComponent().getClassName());

        // 徽章詳情 → 徽章地圖 / Badge detail → badge map
        content.findViewWithTag("missing_badge_NORTH_MASTER").performClick();
        ShadowLooper.idleMainLooper();
        Dialog sheet = ShadowDialog.getLatestDialog();
        assertNotNull(sheet);
        String people = allText(sheet.findViewById(R.id.list_badge_people));
        assertTrue(people, people.contains("阿哲") && people.contains("2026/10/16 獲得"));
        assertFalse(people, people.contains("小美"));
        sheet.findViewById(R.id.btn_badge_on_map).performClick();
        Intent map = Shadows.shadowOf(a).getNextStartedActivity();
        assertEquals(BadgeMapActivity.class.getName(), map.getComponent().getClassName());
        assertEquals("NORTH_MASTER", map.getStringExtra(BadgeMapActivity.EXTRA_CODE));
    }

    @Test
    public void newFriendShowsUpOnReturn() {
        FakeBackend backend = backend();
        ActivityController<MainActivity> c = openAchievements();
        openFriendsTab(c.get());
        backend.on("GET /api/friends", "[" + friend("ade_bike", "阿德") + "]")
                .on("GET /api/friends/requests", "{\"received\":[],\"sent\":[]}")
                .on("GET /api/users/ade_bike/achievements", achievements(0));
        c.pause().stop().restart().start().resume();
        ShadowLooper.idleMainLooper();
        View content = c.get().findViewById(R.id.content);
        assertTrue(allText(content.findViewWithTag("badge_rank_ade_bike")).contains("還沒有徽章"));
        assertNull(content.findViewWithTag("badge_rank_zhe_run"));
        assertEquals(View.GONE, c.get().findViewById(R.id.text_invite_count).getVisibility());
    }

    @Test
    public void aFailedFriendIsNotShownAsZero() {
        backend().fail("GET /api/users/mei_sea/achievements", 500, "{}");
        View content = openFriendsTab(openAchievements().get());
        String mei = allText(content.findViewWithTag("badge_rank_mei_sea"));
        assertTrue(mei, mei.contains("暫時查不到"));
        assertFalse(mei, mei.contains("枚"));
        assertNotNull(content.findViewWithTag("badge_rank_zhe_run"));
    }

    @Test
    public void realAndDemoBadgesAreNeverMixed() {
        backend().fail("GET /api/friends", 500, "{}");
        MainActivity a = openAchievements().get();
        assertFalse(allText(a.findViewById(R.id.content)).contains("有頭像的徽章"));
        String text = allText(openFriendsTab(a));
        assertTrue(text, text.contains("暫時查不到好友的徽章"));
        assertFalse(text, text.contains("阿哲"));
    }

    @Test
    public void withoutABackendTheDemoIsLabeled() {
        MainActivity a = openAchievements().get();
        assertTrue(allText(a.findViewById(R.id.content)).contains("（示範資料）"));
        View content = openFriendsTab(a);
        assertTrue(allText(content).contains("示範資料"));
        assertTrue(allText(content.findViewWithTag("badge_rank_bear_hike")).contains("沒有公開徽章"));
        assertEquals(View.GONE, a.findViewById(R.id.text_invite_count).getVisibility());
    }
}
