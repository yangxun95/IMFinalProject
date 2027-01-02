package com.sportmap.app.gamification;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Rows;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.gamification.GamificationModels.Badge;
import com.sportmap.app.map.BadgeMapActivity;

import java.util.List;

/**
 * 點一枚徽章時從下方滑出的說明：怎麼拿到、我的進度、哪些朋友已經有，可以跳到徽章地圖（畫面 34）。
 * The sheet shown when a badge is tapped: how to earn it, my progress, which friends have it, and a link to the
 * badge map (screen 34).
 */
final class BadgeSheet {

    private BadgeSheet() {
    }

    /** @param demo holders 是示範資料，要標示 / holders is demo data and must be labeled */
    static BottomSheetDialog show(Context c, Badge b, List<FriendBadges> holders, boolean demo) {
        BottomSheetDialog dialog = new BottomSheetDialog(c);
        View root = LayoutInflater.from(c).inflate(R.layout.sheet_badge, null, false);
        int ink = AchievementsFragment.rarityInk(b.rarityLabel);
        AchievementsFragment.showIcon(root.findViewById(R.id.image_icon), b);
        ((TextView) root.findViewById(R.id.text_sheet_badge_name)).setText(b.name);
        TextView rarity = root.findViewById(R.id.text_rarity);
        rarity.setText(b.rarityLabel);
        rarity.setTextColor(Ui.color(c, ink));
        TextView description = root.findViewById(R.id.text_description);
        description.setText(b.description);
        description.setVisibility(b.description == null ? View.GONE : View.VISIBLE);

        LinearLayout people = root.findViewById(R.id.list_badge_people);
        addPerson(people, "我", Ui.color(c, R.color.forest), b.earned ? earnedOn(FriendBadges.date(b.unlockedAt)) : FriendBadges.progress(b));
        if (!b.earned) {
            ProgressBar bar = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
            bar.setProgressDrawable(androidx.core.content.ContextCompat.getDrawable(c, R.drawable.bg_progress));
            bar.setProgressTintList(ColorStateList.valueOf(Ui.color(c, ink)));
            bar.setMax(Math.max(1, b.target));
            bar.setProgress(b.current);
            people.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 6)));
            // 稀有以上只算已驗證的打卡 / Rare badges and above count verified check-ins only
            addNote(people, FriendBadges.left(b) + ("普通".equals(b.rarityLabel) ? "" : "，補登的打卡不算"));
        }
        for (FriendBadges f : holders) {
            Rows.addDivider(people);
            addPerson(people, f.name, FriendsTab.color(c, f), earnedOn(f.dateOf(b.code)));
        }
        if (demo && !holders.isEmpty()) {
            addNote(people, "朋友的徽章是示範資料");
        }

        root.findViewById(R.id.btn_badge_on_map).setOnClickListener(v -> {
            dialog.dismiss();
            c.startActivity(new Intent(c, BadgeMapActivity.class).putExtra(BadgeMapActivity.EXTRA_CODE, b.code));
        });
        dialog.setContentView(root);
        dialog.getBehavior().setSkipCollapsed(true);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.show();
        return dialog;
    }

    private static String earnedOn(String date) {
        return date == null ? "已獲得" : date + " 獲得";
    }

    private static void addPerson(LinearLayout list, String name, int color, String state) {
        Context c = list.getContext();
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, Ui.dp(c, 10), 0, Ui.dp(c, 10));
        row.addView(Ui.avatar(c, name, color, 32, 0));
        TextView n = text(c, name, 15, R.color.text_primary);
        n.setPadding(Ui.dp(c, 10), 0, Ui.dp(c, 8), 0);
        row.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView s = text(c, state, 14, R.color.text_primary);
        s.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(s);
        list.addView(row);
    }

    private static void addNote(LinearLayout list, String text) {
        Context c = list.getContext();
        TextView t = text(c, text, 12, R.color.text_secondary);
        t.setPadding(0, Ui.dp(c, 6), 0, Ui.dp(c, 10));
        list.addView(t);
    }

    private static TextView text(Context c, String value, int sp, int colorRes) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(Ui.color(c, colorRes));
        return t;
    }
}
