package com.sportmap.app.profile;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.ui.Rows;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.integration.IntegrationsActivity;

/**
 * 畫面 15 我的（個人主頁，工作包 B）：個人檔案、成就紀念牆、設定清單。目前是示範資料。
 * Screen 15: profile home (work package B): profile card, achievement wall and settings list. Demo data for now.
 */
public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();

        // 大頭像：白色外框蓋在封面上 / Large avatar with a background-colored ring over the banner
        TextView avatar = Ui.avatar(c, "山林小徑", DemoData.avatarColor("我"), 84, Ui.color(c, R.color.background));
        avatar.setTextSize(30);
        ((LinearLayout) view.findViewById(R.id.row_avatar)).addView(avatar, 0);

        android.text.SpannableStringBuilder handle = new android.text.SpannableStringBuilder("@trail_walker · 稱號：北台灣山友");
        int start = handle.length() - 5;
        handle.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), start, handle.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        handle.setSpan(new android.text.style.ForegroundColorSpan(Ui.color(c, R.color.forest_dark)), start, handle.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((TextView) view.findViewById(R.id.text_handle)).setText(handle);

        LinearLayout sports = view.findViewById(R.id.row_sports);
        sports.addView(sportTag("HIKE"));
        sports.addView(sportTag("RUN"));

        LinearLayout stats = view.findViewById(R.id.row_profile_stats);
        addStat(stats, "23", "點亮地點");
        addStat(stats, "6/22", "縣市");
        addStat(stats, "14", "徽章");
        addStat(stats, "8", "好友");

        LinearLayout wall = view.findViewById(R.id.row_wall);
        addWallBadge(wall, "雪季限定", "史詩", R.drawable.ic_snow, R.color.rarity_epic, R.color.rarity_epic_bg);
        addWallBadge(wall, "百岳初登", "稀有", R.drawable.ic_mountain, R.color.rarity_rare, R.color.rarity_rare_bg);
        addWallBadge(wall, "夜行者", "普通", R.drawable.ic_moon, R.color.rarity_common, R.color.rarity_common_bg);

        LinearLayout settings = view.findViewById(R.id.list_settings);
        addNavRow(settings, R.drawable.ic_bell, "通知", "3", true, NotificationsActivity.class);
        addNavRow(settings, R.drawable.ic_sync, "Strava／Garmin 串接", "2 個地點待確認", false, IntegrationsActivity.class);
        addNavRow(settings, R.drawable.ic_shield, "隱私與雲端同步", "已同步", false, PrivacyActivity.class);

        view.findViewById(R.id.btn_edit_profile).setOnClickListener(v -> startActivity(new Intent(c, ProfileEditActivity.class)));
        view.findViewById(R.id.link_all_badges).setOnClickListener(v ->
                ((BottomNavigationView) requireActivity().findViewById(R.id.bottom_nav)).setSelectedItemId(R.id.nav_achievements));
        // 登出：回到歡迎頁並清掉其他畫面 / Log out: back to the welcome screen, clearing other screens
        view.findViewById(R.id.btn_logout).setOnClickListener(v -> {
            Intent intent = new Intent(c, com.sportmap.app.auth.WelcomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private TextView sportTag(String sport) {
        Context c = requireContext();
        TextView t = new TextView(c);
        t.setText(Sports.label(sport));
        t.setTextSize(12);
        t.setTextColor(Ui.color(c, R.color.text_primary));
        t.setBackgroundResource(R.drawable.bg_tag_sand);
        t.setPadding(Ui.dp(c, 10), Ui.dp(c, 3), Ui.dp(c, 10), Ui.dp(c, 3));
        android.graphics.drawable.GradientDrawable dot = new android.graphics.drawable.GradientDrawable();
        dot.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        dot.setColor(Ui.color(c, Sports.color(sport)));
        dot.setSize(Ui.dp(c, 8), Ui.dp(c, 8));
        t.setCompoundDrawablesRelativeWithIntrinsicBounds(dot, null, null, null);
        t.setCompoundDrawablePadding(Ui.dp(c, 5));
        t.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(Ui.dp(c, 6));
        t.setLayoutParams(lp);
        return t;
    }

    private void addStat(LinearLayout row, String value, String label) {
        Context c = requireContext();
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView v = new TextView(c);
        v.setText(value);
        v.setTextSize(18);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setTextColor(Ui.color(c, R.color.text_primary));
        TextView l = new TextView(c);
        l.setText(label);
        l.setTextSize(11);
        l.setTextColor(Ui.color(c, R.color.text_secondary));
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        col.addView(v);
        col.addView(l);
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
    }

    private void addWallBadge(LinearLayout row, String name, String rarity, int icon, int ink, int tint) {
        Context c = requireContext();
        LinearLayout tile = new LinearLayout(c);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setBackgroundResource(R.drawable.bg_card);
        tile.setPadding(0, Ui.dp(c, 12), 0, Ui.dp(c, 12));
        ImageView image = new ImageView(c);
        image.setImageResource(icon);
        image.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(image, tint);
        Ui.tint(image, ink);
        int p = Ui.dp(c, 12);
        image.setPadding(p, p, p, p);
        tile.addView(image, new LinearLayout.LayoutParams(Ui.dp(c, 48), Ui.dp(c, 48)));
        TextView n = new TextView(c);
        n.setText(name);
        n.setTextSize(13);
        n.setTypeface(Typeface.DEFAULT_BOLD);
        n.setTextColor(Ui.color(c, R.color.text_primary));
        n.setPadding(0, Ui.dp(c, 6), 0, 0);
        n.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.addView(n);
        TextView r = new TextView(c);
        r.setText(rarity);
        r.setTextSize(11);
        r.setTextColor(Ui.color(c, ink));
        r.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.addView(r);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (row.getChildCount() > 0) {
            lp.setMarginStart(Ui.dp(c, 8));
        }
        row.addView(tile, lp);
    }

    // 設定清單一列；countBadge=true 時狀態顯示成紅褐色圓點數字 / Settings row; a count badge when countBadge is true
    private void addNavRow(LinearLayout list, int icon, String label, String status, boolean countBadge, Class<?> target) {
        Context c = requireContext();
        if (list.getChildCount() > 0) {
            Rows.addDivider(list);
        }
        View row = LayoutInflater.from(c).inflate(R.layout.item_nav_row, list, false);
        ((ImageView) row.findViewById(R.id.image_icon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.text_label)).setText(label);
        TextView s = row.findViewById(R.id.text_status);
        s.setText(status);
        if (countBadge) {
            s.setBackground(Ui.rounded(Ui.color(c, R.color.status_backfill_dot), Ui.dp(c, 11)));
            s.setTextColor(Ui.color(c, R.color.text_on_dark));
            s.setGravity(Gravity.CENTER);
            s.setMinWidth(Ui.dp(c, 22));
            s.setPadding(Ui.dp(c, 6), Ui.dp(c, 2), Ui.dp(c, 6), Ui.dp(c, 2));
            s.setContentDescription(status + " 則未讀");
        }
        row.setOnClickListener(v -> startActivity(new Intent(c, target)));
        list.addView(row);
    }
}
