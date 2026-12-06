package com.sportmap.app.profile;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.android.material.tabs.TabLayout;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Rows;
import com.sportmap.app.common.ui.SimplePageActivity;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.footprint.JournalActivity;
import com.sportmap.app.integration.IntegrationsActivity;
import com.sportmap.app.map.PlaceDetailActivity;
import com.sportmap.app.social.GroupDetailActivity;

/**
 * 畫面 17 通知中心（工作包 B）：「全部通知」（未讀小圓點、全部標為已讀、點了跳到相關畫面）與「通知設定」。
 * 目前是示範資料。
 *
 * Screen 17: notification center (work package B): "All" (unread dots, mark all read, tap to open the
 * related screen) and "Settings". Demo data for now.
 */
public class NotificationsActivity extends SimplePageActivity {

    // 群組、圖示、圖示底色、圖示顏色、內容、時間、未讀、要開的畫面
    // Group, icon, icon background, icon color, text, time, unread, target screen
    private static final Object[][] ITEMS = {
            {"今天", R.drawable.ic_sync, R.color.sage, R.color.forest_dark, "Strava 匯入 1 筆新活動「週六晨騎」，有 2 個地點等你確認", "10 分鐘前", true, IntegrationsActivity.class},
            {"今天", R.drawable.ic_heart, R.color.status_backfill_bg, R.color.status_backfill_text, "阿哲、小美 和另外 10 人為你的日誌「合歡山主峰 雪季登頂」加油", "1 小時前", true, JournalActivity.class},
            {"今天", R.drawable.ic_team, R.color.rarity_rare_bg, R.color.rarity_rare, "大熊 報名了你的揪團「合歡山雪季看星星」（3 / 8 人）", "3 小時前", true, GroupDetailActivity.class},
            {"本週", R.drawable.ic_calendar, R.color.sand, R.color.text_primary, "揪團提醒：「12/14 七星山日出團」週日 04:30 在小油坑停車場集合", "昨天", false, GroupDetailActivity.class},
            {"本週", R.drawable.ic_snow, R.color.rarity_epic_bg, R.color.rarity_epic, "季節限定開始！12/1–2/28 在合歡山打卡可得「雪季限定」徽章", "12/1", false, PlaceDetailActivity.class},
            {"本週", R.drawable.ic_star, R.color.rarity_rare_bg, R.color.rarity_rare, "團體挑戰「12 月合力點亮 30 個地點」已完成 60%", "11/30", false, null},
    };

    private boolean allRead = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPageTitle("通知");

        TabLayout tabs = new TabLayout(this);
        tabs.setId(R.id.notification_tabs);
        tabs.setBackgroundColor(Ui.color(this, R.color.background));
        tabs.setSelectedTabIndicatorColor(Ui.color(this, R.color.forest));
        tabs.setTabTextColors(Ui.color(this, R.color.text_secondary), Ui.color(this, R.color.text_primary));
        tabs.addTab(tabs.newTab().setText("全部通知"));
        tabs.addTab(tabs.newTab().setText("通知設定"));
        LinearLayout.LayoutParams tlp = matchWrap(0);
        tlp.setMargins(Ui.dp(this, 20), 0, Ui.dp(this, 20), 0);
        top.addView(tabs, tlp);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                render(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        render(0);
    }

    private void render(int tab) {
        content.removeAllViews();
        content.setAlpha(0f);
        content.animate().alpha(1f).setDuration(180).start();
        if (tab == 0) {
            renderList();
        } else {
            renderSettings();
        }
    }

    private void renderList() {
        int unread = 0;
        for (Object[] item : ITEMS) {
            if ((boolean) item[6] && !allRead) {
                unread++;
            }
        }
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView count = text(unread > 0 ? unread + " 則未讀" : "沒有未讀通知", 13, false, R.color.text_secondary);
        count.setId(R.id.text_unread);
        head.addView(count, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView markAll = text("全部標為已讀", 13, true, R.color.forest);
        markAll.setId(R.id.btn_mark_all_read);
        markAll.setGravity(Gravity.CENTER_VERTICAL);
        markAll.setMinHeight(Ui.dp(this, 44));
        markAll.setOnClickListener(v -> {
            allRead = true;
            render(0);
        });
        head.addView(markAll);
        content.addView(head, matchWrap(6));

        String lastGroup = "";
        for (Object[] item : ITEMS) {
            if (!item[0].equals(lastGroup)) {
                lastGroup = (String) item[0];
                TextView g = text(lastGroup, 13, false, R.color.text_secondary);
                g.setPadding(0, Ui.dp(this, 8), 0, 0);
                content.addView(g);
            }
            content.addView(itemView(item), matchWrap(8));
        }
    }

    private View itemView(Object[] item) {
        boolean unread = (boolean) item[6] && !allRead;
        LinearLayout row = new LinearLayout(this);
        row.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        GradientDrawable bg = Ui.rounded(unread ? Ui.color(this, R.color.surface) : 0x00000000, Ui.dp(this, 14));
        bg.setStroke(Ui.dp(this, 1), Ui.color(this, R.color.border));
        row.setBackground(bg);
        row.setClickable(true);
        row.setFocusable(true);

        ImageView icon = new ImageView(this);
        icon.setImageResource((int) item[1]);
        icon.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(icon, (int) item[2]);
        Ui.tint(icon, (int) item[3]);
        int p = Ui.dp(this, 10);
        icon.setPadding(p, p, p, p);
        row.addView(icon, new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40)));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 8), 0);
        TextView body = text((String) item[4], 14, false, R.color.text_primary);
        body.setLineSpacing(Ui.dp(this, 2), 1f);
        texts.addView(body);
        TextView when = text((String) item[5], 12, false, R.color.text_secondary);
        when.setPadding(0, Ui.dp(this, 2), 0, 0);
        texts.addView(when);
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        View dot = new View(this);
        dot.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(dot, R.color.status_backfill_dot);
        dot.setVisibility(unread ? View.VISIBLE : View.INVISIBLE);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(Ui.dp(this, 10), Ui.dp(this, 10));
        dlp.topMargin = Ui.dp(this, 6);
        row.addView(dot, dlp);
        row.setContentDescription((unread ? "未讀，" : "") + item[4] + "，" + item[5]);

        Class<?> target = (Class<?>) item[7];
        if (target != null) {
            row.setOnClickListener(v -> startActivity(new Intent(this, target)));
        }
        return row;
    }

    private void renderSettings() {
        LinearLayout card = Rows.card(this);
        String[][] switches = {
                {"好友動態", "加油、留言、好友點亮新地點"}, {"揪團", "報名、集合提醒、取消通知"},
                {"徽章與成就", "解鎖新徽章、團體挑戰進度"}, {"季節限定活動", "限定徽章開始與結束前提醒"},
                {"Strava／Garmin 匯入", "有新地點等你確認時"}, {"安全逾時提醒", "預計下山時間過了還沒回報時"}};
        for (String[] s : switches) {
            Rows.addSwitch(card, s[0], s[1], true, on -> { });
        }
        content.addView(card);

        LinearLayout quiet = Rows.card(this);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text("勿擾時段", 15, false, R.color.text_primary));
        texts.addView(text("安全提醒不受勿擾影響", 12, false, R.color.text_secondary));
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text("22:00 – 07:00", 14, true, R.color.text_primary));
        quiet.addView(row);
        content.addView(quiet);
    }
}
