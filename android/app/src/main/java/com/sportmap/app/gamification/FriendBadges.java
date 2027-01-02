package com.sportmap.app.gamification;

import com.sportmap.app.gamification.GamificationModels.Badge;
import com.sportmap.app.gamification.GamificationModels.FriendAccount;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 一位朋友和他已獲得的徽章，以及和我比較的計算（成就的好友分頁用）。純 Java，不碰畫面。
 * One friend with the badges they earned, plus the comparison with mine (for the friends tab of the achievements
 * screen). Plain Java, no views.
 */
final class FriendBadges {

    final String username;
    final String name;
    final String avatarColor;
    /** 對方不公開徽章（403）/ They keep their badges private (403) */
    final boolean hidden;
    // 徽章代碼 → 獲得時間；null＝看不到（不公開或暫時查不到）/ Badge code to unlock time; null = not available
    private final Map<String, String> earned;

    private FriendBadges(FriendAccount f, boolean hidden, Map<String, String> earned) {
        this.username = f.username;
        this.name = f.name == null || f.name.isEmpty() ? f.username : f.name;
        this.avatarColor = f.avatarColor;
        this.hidden = hidden;
        this.earned = earned;
    }

    static FriendBadges of(FriendAccount f, List<Badge> badges) {
        Map<String, String> earned = new HashMap<>();
        if (badges != null) {
            for (Badge b : badges) {
                if (b.earned && b.code != null) {
                    earned.put(b.code, b.unlockedAt);
                }
            }
        }
        return new FriendBadges(f, false, earned);
    }

    /** 對方不公開徽章 / They keep their badges private */
    static FriendBadges hidden(FriendAccount f) {
        return new FriendBadges(f, true, null);
    }

    /** 這次查不到（例如後端出錯），不能當成 0 枚 / Could not be loaded this time; must not look like 0 badges */
    static FriendBadges unavailable(FriendAccount f) {
        return new FriendBadges(f, false, null);
    }

    /** 知道他有哪些徽章 / Whether their badges are known */
    boolean known() {
        return earned != null;
    }

    int count() {
        return earned == null ? 0 : earned.size();
    }

    boolean has(String code) {
        return earned != null && code != null && earned.containsKey(code);
    }

    /** 獲得日期，例如 2026/10/16；不知道是 null / Date earned, e.g. 2026/10/16; null if unknown */
    String dateOf(String code) {
        return earned == null ? null : date(earned.get(code));
    }

    /** 有這枚徽章的朋友 / Friends who have this badge */
    static List<FriendBadges> holders(List<FriendBadges> friends, String code) {
        List<FriendBadges> list = new ArrayList<>();
        for (FriendBadges f : friends) {
            if (f.has(code)) {
                list.add(f);
            }
        }
        return list;
    }

    /** 我還沒有、但至少一位朋友有的徽章，快完成的排前面 / Badges I lack that a friend has, closest to done first */
    static List<Badge> missing(List<Badge> mine, List<FriendBadges> friends) {
        List<Badge> list = new ArrayList<>();
        for (Badge b : mine) {
            if (!b.earned && !holders(friends, b.code).isEmpty()) {
                list.add(b);
            }
        }
        list.sort((a, b) -> Double.compare(ratio(b), ratio(a)));
        return list;
    }

    /** 朋友排行：徽章多的在前，看不到的放最後 / Friends by badge count; unavailable ones last */
    static List<FriendBadges> ranked(List<FriendBadges> friends) {
        List<FriendBadges> list = new ArrayList<>(friends);
        list.sort((a, b) -> a.known() != b.known() ? (a.known() ? -1 : 1) : Integer.compare(b.count(), a.count()));
        return list;
    }

    /** 名次：比 count 多的人數＋1，同分同名次 / Place: people with more than count, plus one; ties share a place */
    static int place(int count, int myCount, List<FriendBadges> friends) {
        int better = myCount > count ? 1 : 0;
        for (FriendBadges f : friends) {
            if (f.known() && f.count() > count) {
                better++;
            }
        }
        return better + 1;
    }

    /** 「還差 1 個地點」/ "1 more place" */
    static String left(Badge b) {
        return String.format(Locale.US, "還差 %,d%s", Math.max(0, b.target - b.current), b.unit == null ? "" : " " + b.unit);
    }

    /** 「9 / 10」、「1,146 / 2,000」 */
    static String progress(Badge b) {
        return String.format(Locale.US, "%,d / %,d", b.current, b.target);
    }

    /** 「2026-10-16T08:00:00」→「2026/10/16」 */
    static String date(String unlockedAt) {
        return unlockedAt == null || unlockedAt.length() < 10 ? null : unlockedAt.substring(0, 10).replace('-', '/');
    }

    private static double ratio(Badge b) {
        return b.target <= 0 ? 0 : (double) b.current / b.target;
    }

    /**
     * 示範資料：和朋友的獎章（畫面 35）的示範好友相同。
     * Demo data: the same demo friends as on the friend badges screen (screen 35).
     */
    static List<FriendBadges> demo() {
        List<FriendBadges> list = new ArrayList<>();
        list.add(demo("zhe_run", "阿哲", "#8E5BB5", "FIRST_LIGHT", "BAIYUE_FIRST", "NIGHT_OWL", "NORTH_MASTER",
                "MORNING_RUNNER", "TEN_TRIPS", "EAST_COAST"));
        list.add(demo("mei_sea", "小美", "#2F6DA8", "FIRST_LIGHT", "NIGHT_OWL", "NORTH_MASTER", "OCEAN_CHILD",
                "TEN_TRIPS"));
        list.add(hidden(new FriendAccount("bear_hike", "大熊", "#A85F32")));
        return list;
    }

    private static FriendBadges demo(String username, String name, String color, String... codes) {
        Map<String, String> earned = new HashMap<>();
        for (String code : Arrays.asList(codes)) {
            earned.put(code, null);
        }
        return new FriendBadges(new FriendAccount(username, name, color), false, earned);
    }
}
