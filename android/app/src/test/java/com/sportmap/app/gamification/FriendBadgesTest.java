package com.sportmap.app.gamification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.sportmap.app.gamification.GamificationModels.Badge;
import com.sportmap.app.gamification.GamificationModels.FriendAccount;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 和朋友比較徽章的計算，不用畫面 / The badge comparison, without any screen.
 */
public class FriendBadgesTest {

    private static Badge badge(String code, int current, int target, String unit) {
        return new Badge(code, code, null, "稀有", "star", current, target, unit);
    }

    private static FriendBadges friend(String username, String... earned) {
        List<Badge> list = new ArrayList<>();
        for (String code : earned) {
            Badge b = badge(code, 1, 1, "次");
            b.unlockedAt = "2026-10-16T08:00:00";
            list.add(b);
        }
        return FriendBadges.of(new FriendAccount(username, username, "#8E5BB5"), list);
    }

    private static String codes(List<Badge> badges) {
        StringBuilder s = new StringBuilder();
        for (Badge b : badges) {
            s.append(b.code);
        }
        return s.toString();
    }

    @Test
    public void missingIsWhatAFriendHasAndIDoNotClosestFirst() {
        List<Badge> mine = Arrays.asList(badge("A", 1, 1, "次"), badge("B", 2, 10, "次"), badge("C", 9, 10, "次"),
                badge("D", 9, 10, "次"));
        List<FriendBadges> friends = Arrays.asList(friend("zhe", "A", "B", "C"), friend("mei", "A", "C"));
        // A 我有了、D 沒有朋友有 / I have A; no friend has D
        assertEquals("CB", codes(FriendBadges.missing(mine, friends)));
        assertEquals("C", codes(FriendBadges.missing(mine, Collections.singletonList(friends.get(1)))));
        assertEquals(2, FriendBadges.holders(friends, "C").size());
    }

    @Test
    public void rankingPutsUnavailableFriendsLastAndSharesPlacesOnTies() {
        FriendAccount account = new FriendAccount("bear", "大熊", null);
        List<FriendBadges> friends = Arrays.asList(FriendBadges.hidden(account), friend("one", "A"),
                friend("two", "A", "B"), friend("alsoTwo", "B", "C"), FriendBadges.unavailable(account));
        List<FriendBadges> ranked = FriendBadges.ranked(friends);
        assertEquals("two", ranked.get(0).username);
        assertEquals("alsoTwo", ranked.get(1).username);
        assertEquals("one", ranked.get(2).username);
        assertFalse(ranked.get(3).known());
        // 我 3 枚第 1；兩個 2 枚同為第 2；1 枚第 4 / Me with 3 is 1st, both with 2 share 2nd, the one with 1 is 4th
        assertEquals(1, FriendBadges.place(3, 3, friends));
        assertEquals(2, FriendBadges.place(2, 3, friends));
        assertEquals(4, FriendBadges.place(1, 3, friends));
    }

    @Test
    public void onlyEarnedBadgesCountForAFriend() {
        FriendBadges f = FriendBadges.of(new FriendAccount("zhe", "", null),
                Arrays.asList(badge("A", 1, 1, "次"), badge("B", 2, 10, "次")));
        assertEquals(1, f.count());
        assertTrue(f.has("A"));
        assertFalse(f.has("B"));
        assertFalse(f.has(null));
        assertEquals("zhe", f.name);   // 沒有名字就用使用者名稱 / Falls back to the user name
    }

    @Test
    public void texts() {
        assertEquals("還差 1 個地點", FriendBadges.left(badge("A", 9, 10, "個地點")));
        assertEquals("還差 1,063 km", FriendBadges.left(badge("A", 937, 2000, "km")));
        assertEquals("還差 3", FriendBadges.left(badge("A", 0, 3, null)));   // 舊後端沒有 unit / Older backend without unit
        assertEquals("1,146 / 2,000", FriendBadges.progress(badge("A", 1146, 2000, "km")));
        assertEquals("2026/10/16", friend("zhe", "A").dateOf("A"));
        assertNull(FriendBadges.date(null));
    }
}
