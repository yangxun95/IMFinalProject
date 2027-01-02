package com.sportmap.app.gamification;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.sportmap.app.R;
import com.sportmap.app.common.ui.Rows;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.gamification.GamificationModels.Badge;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 成就的「好友」分頁：上面列出朋友有、我還沒有的徽章，下面是好友徽章排行，最後是加好友。
 * 只負責畫面；計算在 FriendBadges，資料由 AchievementsFragment 載入。
 *
 * The friends tab of the achievements screen: badges friends have and I don't, then the badge ranking, then add
 * friends. Views only; the comparison is in FriendBadges and AchievementsFragment loads the data.
 */
final class FriendsTab {

    /** 點了之後要做什麼 / What taps do */
    interface Actions {
        void openBadge(Badge b);

        void openFriend(FriendBadges f);

        void addFriend();
    }

    private FriendsTab() {
    }

    /**
     * @param mine    我的全部徽章，含還沒拿到的 / all my badges, including ones not earned yet
     * @param myCount 我拿到幾枚（和上方統計相同）/ how many I earned, as in the summary above
     * @param demo    顯示的是示範資料，要標示 / demo data is shown and must be labeled
     */
    static void show(LinearLayout content, List<Badge> mine, int myCount, List<FriendBadges> friends, boolean demo,
                     Actions actions) {
        Context c = content.getContext();
        LayoutInflater inflater = LayoutInflater.from(c);

        if (friends.isEmpty()) {
            showMessage(content, "還沒有好友。加好友之後，就能比較彼此的徽章。", actions);
            return;
        }

        // 朋友有、我還沒有 / Badges friends have and I don't
        List<Badge> missing = FriendBadges.missing(mine, friends);
        header(content, "朋友有、你還沒有", demo ? "示範資料" : missing.size() + " 枚", 0);
        for (Badge b : missing) {
            content.addView(missingRow(inflater, content, b, FriendBadges.holders(friends, b.code), actions));
        }
        if (missing.isEmpty()) {
            content.addView(note(c, "目前沒有。朋友公開的徽章，你都有了！"));
        }

        // 好友徽章排行：每一列的長條和最多的人相比 / Badge ranking; bars are relative to the highest count
        header(content, "好友徽章排行", demo ? "示範資料" : "只算公開的徽章", 20);
        LinearLayout card = Rows.card(c);
        int pad = Ui.dp(c, 4);
        card.setPadding(pad, pad, pad, pad);
        ((LinearLayout.LayoutParams) card.getLayoutParams()).topMargin = 0;
        card.setTag("friend_badge_ranking");
        int top = Math.max(1, myCount);
        for (FriendBadges f : friends) {
            top = Math.max(top, f.count());
        }
        boolean meShown = false;
        for (FriendBadges f : FriendBadges.ranked(friends)) {
            // 同分時我排前面 / On a tie I come first
            if (!meShown && (!f.known() || f.count() <= myCount)) {
                card.addView(myRow(inflater, card, myCount, top, friends));
                meShown = true;
            }
            card.addView(friendRow(inflater, card, f, mine, myCount, top, friends, actions));
        }
        if (!meShown) {
            card.addView(myRow(inflater, card, myCount, top, friends));
        }
        content.addView(card);
        content.addView(addFriendRow(c, actions));
    }

    /** 沒有資料可以比較時的說明 / Shown when there is nothing to compare */
    static void showMessage(LinearLayout content, String message, Actions actions) {
        content.addView(note(content.getContext(), message));
        content.addView(addFriendRow(content.getContext(), actions));
    }

    private static View missingRow(LayoutInflater inflater, ViewGroup parent, Badge b, List<FriendBadges> holders,
                                   Actions actions) {
        Context c = parent.getContext();
        View row = inflater.inflate(R.layout.item_friend_missing_badge, parent, false);
        row.setTag("missing_badge_" + b.code);
        AchievementsFragment.showIcon(row.findViewById(R.id.image_icon), b);
        ((TextView) row.findViewById(R.id.text_name)).setText(b.name);
        TextView rarity = row.findViewById(R.id.text_rarity);
        rarity.setText(b.rarityLabel);
        rarity.setTextColor(Ui.color(c, AchievementsFragment.rarityInk(b.rarityLabel)));
        showProgress(row.findViewById(R.id.progress), b.current, b.target, AchievementsFragment.rarityInk(b.rarityLabel));
        String progress = "你 " + FriendBadges.progress(b) + "，" + FriendBadges.left(b);
        ((TextView) row.findViewById(R.id.text_progress)).setText(progress);
        ((FrameLayout) row.findViewById(R.id.slot_faces)).addView(faces(c, holders, 28, 3));
        row.setContentDescription(b.name + "，" + b.rarityLabel + "，" + progress + "，" + names(holders) + "已經有了");
        row.setOnClickListener(v -> actions.openBadge(b));
        return row;
    }

    private static View myRow(LayoutInflater inflater, ViewGroup parent, int myCount, int top, List<FriendBadges> friends) {
        Context c = parent.getContext();
        View row = inflater.inflate(R.layout.item_friend_badge_rank, parent, false);
        row.setTag("badge_rank_me");
        row.setBackground(Ui.rounded(Ui.color(c, R.color.sage), Ui.dp(c, 13)));
        ((TextView) row.findViewById(R.id.text_place)).setText(String.valueOf(FriendBadges.place(myCount, myCount, friends)));
        ((FrameLayout) row.findViewById(R.id.slot_avatar)).addView(Ui.avatar(c, "我", Ui.color(c, R.color.forest), 40, 0));
        ((TextView) row.findViewById(R.id.text_name)).setText("我");
        showProgress(row.findViewById(R.id.progress), myCount, top, R.color.forest);
        row.findViewById(R.id.text_note).setVisibility(View.GONE);
        ((TextView) row.findViewById(R.id.text_count)).setText(myCount + " 枚");
        return row;
    }

    private static View friendRow(LayoutInflater inflater, ViewGroup parent, FriendBadges f, List<Badge> mine, int myCount,
                                  int top, List<FriendBadges> friends, Actions actions) {
        Context c = parent.getContext();
        View row = inflater.inflate(R.layout.item_friend_badge_rank, parent, false);
        row.setTag("badge_rank_" + f.username);
        ((FrameLayout) row.findViewById(R.id.slot_avatar)).addView(Ui.avatar(c, f.name, color(c, f), 40, 0));
        ((TextView) row.findViewById(R.id.text_name)).setText(f.name);
        TextView note = row.findViewById(R.id.text_note);
        if (f.known()) {
            ((TextView) row.findViewById(R.id.text_place)).setText(String.valueOf(FriendBadges.place(f.count(), myCount, friends)));
            showProgress(row.findViewById(R.id.progress), f.count(), top, R.color.moss);
            ((TextView) row.findViewById(R.id.text_count)).setText(f.count() + " 枚");
            int more = FriendBadges.missing(mine, Collections.singletonList(f)).size();
            if (more > 0) {
                note.setText(String.format(Locale.US, "有 %d 枚你還沒有", more));
                note.setTextColor(Ui.color(c, R.color.forest));
                note.setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                note.setText(f.count() == 0 ? "還沒有徽章" : "你全部都有了");
            }
        } else {
            // 看不到：沒有名次，也不寫 0 枚 / Not available: no place, and never "0"
            ((TextView) row.findViewById(R.id.text_place)).setText("–");
            row.findViewById(R.id.progress).setVisibility(View.GONE);
            row.findViewById(R.id.text_count).setVisibility(View.GONE);
            note.setText(f.hidden ? "沒有公開徽章" : "暫時查不到");
            if (f.hidden) {
                ImageView lock = row.findViewById(R.id.image_lock);
                lock.setVisibility(View.VISIBLE);
                Ui.tint(lock, R.color.text_secondary);
            }
        }
        row.setOnClickListener(v -> actions.openFriend(f));
        return row;
    }

    private static View addFriendRow(Context c, Actions actions) {
        TextView t = new TextView(c);
        t.setTag("friends_tab_add");
        t.setText("＋ 加好友");
        t.setGravity(Gravity.CENTER);
        t.setTextSize(15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Ui.color(c, R.color.forest));
        t.setBackgroundResource(R.drawable.bg_dashed_add);
        t.setOnClickListener(v -> actions.addFriend());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 52));
        lp.topMargin = Ui.dp(c, 12);
        t.setLayoutParams(lp);
        return t;
    }

    // 段落標題，右邊是小字 / Section title with small text on the right
    private static void header(LinearLayout content, String title, String side, int topDp) {
        Context c = content.getContext();
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new TextView(c);
        t.setText(title);
        t.setTextAppearance(R.style.TextAppearance_SportMap_Section);
        row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView s = new TextView(c);
        s.setText(side);
        s.setTextSize(12);
        s.setTextColor(Ui.color(c, R.color.text_secondary));
        row.addView(s);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, topDp);
        lp.bottomMargin = Ui.dp(c, 10);
        content.addView(row, lp);
    }

    private static View note(Context c, String text) {
        LinearLayout card = Rows.card(c);
        int p = Ui.dp(c, 14);
        card.setPadding(p, p, p, p);
        ((LinearLayout.LayoutParams) card.getLayoutParams()).topMargin = 0;
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextAppearance(R.style.TextAppearance_SportMap_Secondary);
        card.addView(t);
        return card;
    }

    private static void showProgress(ProgressBar bar, int value, int max, int colorRes) {
        bar.setProgressTintList(ColorStateList.valueOf(Ui.color(bar.getContext(), colorRes)));
        bar.setMax(Math.max(1, max));
        bar.setProgress(value);
    }

    // ===== 頭像 / Avatars =====

    /** 疊在一起的小頭像，最多 max 個，再多就寫「+2」/ Overlapping avatars, at most max; the rest become "+2" */
    static LinearLayout faces(Context c, List<FriendBadges> friends, int sizeDp, int max) {
        LinearLayout row = new LinearLayout(c);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        int shown = friends.size() > max ? max - 1 : friends.size();
        for (int i = 0; i < shown; i++) {
            addFace(row, friends.get(i).name, color(c, friends.get(i)), sizeDp);
        }
        if (friends.size() > shown) {
            TextView more = addFace(row, "+", Ui.color(c, R.color.text_secondary), sizeDp);
            more.setText(String.format(Locale.US, "+%d", friends.size() - shown));
        }
        return row;
    }

    private static TextView addFace(LinearLayout row, String name, int fill, int sizeDp) {
        Context c = row.getContext();
        TextView face = Ui.avatar(c, name, fill, sizeDp, Ui.color(c, R.color.surface));
        face.setTextSize(sizeDp * 0.38f);
        face.setIncludeFontPadding(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(c, sizeDp), Ui.dp(c, sizeDp));
        if (row.getChildCount() > 0) {
            lp.setMarginStart(-Ui.dp(c, sizeDp * 0.3f));
        }
        row.addView(face, lp);
        return face;
    }

    static int color(Context c, FriendBadges f) {
        try {
            return Color.parseColor(f.avatarColor);
        } catch (RuntimeException e) {   // 沒有顏色或格式不對 / No color, or not a color
            return Ui.color(c, R.color.text_secondary);
        }
    }

    /** 「阿哲、小美」 */
    static String names(List<FriendBadges> friends) {
        StringBuilder s = new StringBuilder();
        for (FriendBadges f : friends) {
            s.append(s.length() == 0 ? "" : "、").append(f.name);
        }
        return s.toString();
    }
}
