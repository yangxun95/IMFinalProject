package com.sportmap.app.event;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;

import java.util.Calendar;

/**
 * 畫面 29 賽事日曆（工作包 J）：依月份與運動篩選、收藏，點了看賽事詳情。
 * 賽事名稱都是示範用，不是真實活動；之後由工作包 J 改成後端資料。
 *
 * Screen 29: event calendar (work package J): filter by month and sport, bookmark, open the detail.
 * Event names are made up for the demo; package J replaces them with backend data.
 */
public class EventsFragment extends Fragment {

    // 日期、運動、名稱、縣市、報名狀態 / Date, sport, name, county, registration status
    private static final String[][] EVENTS = {
            {"2026-12-20", "BIKE", "日月潭環湖自行車節", "南投縣", "報名已截止"},
            {"2026-12-27", "WATER", "北海岸冬泳挑戰", "新北市", "報名至 12/15"},
            {"2027-01-10", "RUN", "淡水河岸半程馬拉松", "新北市", "報名至 12/20 · 剩 15 天"},
            {"2027-01-24", "HIKE", "合歡山雪地健行日", "南投縣", "報名至 1/10"},
            {"2027-02-14", "RUN", "雙人情人節路跑", "台中市", "1/5 開放報名"},
            {"2027-02-28", "BIKE", "花東縱谷單車挑戰", "台東縣", "1/15 開放報名"},
            {"2027-03-08", "WATER", "墾丁海泳 1500 m", "屏東縣", "2/1 開放報名"},
            {"2027-03-21", "HIKE", "玉山步道淨山健行", "南投縣", "2/10 開放報名"},
    };
    private static final int[] MONTHS = {12, 1, 2, 3};
    private static final String[] WEEKDAYS = {"週日", "週一", "週二", "週三", "週四", "週五", "週六"};

    private final boolean[] saved = {false, false, true, false, false, false, false, false};
    private int month = 1;
    private String sport = null;
    private LinearLayout cards;
    private TextView count;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        LinearLayout list = view.findViewById(R.id.list);

        ChipGroup months = chipRow(list);
        months.setId(R.id.chips_month);
        for (int m : MONTHS) {
            addChip(months, m + " 月", m == month, null, () -> {
                month = m;
                render();
            });
        }
        ChipGroup sports = chipRow(list);
        addChip(sports, "全部", true, null, () -> {
            sport = null;
            render();
        });
        for (String s : Sports.ORDER) {
            addChip(sports, Sports.label(s), false, s, () -> {
                sport = s;
                render();
            });
        }
        count = new TextView(c);
        count.setTextSize(12);
        count.setTextColor(Ui.color(c, R.color.text_secondary));
        count.setPadding(0, Ui.dp(c, 8), 0, 0);
        list.addView(count);
        cards = new LinearLayout(c);
        cards.setId(R.id.list_events);
        cards.setOrientation(LinearLayout.VERTICAL);
        list.addView(cards);
        render();
    }

    private ChipGroup chipRow(LinearLayout list) {
        Context c = requireContext();
        HorizontalScrollView scroll = new HorizontalScrollView(c);
        scroll.setHorizontalScrollBarEnabled(false);
        ChipGroup group = new ChipGroup(c);
        group.setSingleSelection(true);
        group.setSelectionRequired(true);
        group.setSingleLine(true);
        group.setChipSpacingHorizontal(Ui.dp(c, 8));
        scroll.addView(group);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 4);
        list.addView(scroll, lp);
        return group;
    }

    private void addChip(ChipGroup group, String label, boolean checked, @Nullable String sportDot, Runnable onPick) {
        Chip chip = (Chip) LayoutInflater.from(requireContext()).inflate(R.layout.item_chip, group, false);
        chip.setText(label);
        chip.setChecked(checked);
        if (sportDot != null) {
            chip.setChipIconResource(R.drawable.bg_circle);
            chip.setChipIconTint(android.content.res.ColorStateList.valueOf(Ui.color(requireContext(), Sports.color(sportDot))));
            chip.setChipIconSize(Ui.dp(requireContext(), 8));
            chip.setChipIconVisible(true);
        }
        chip.setOnCheckedChangeListener((b, isChecked) -> {
            if (isChecked) {
                onPick.run();
            }
        });
        group.addView(chip);
    }

    private void render() {
        cards.removeAllViews();
        int n = 0;
        for (int i = 0; i < EVENTS.length; i++) {
            String[] e = EVENTS[i];
            int m = Integer.parseInt(e[0].split("-")[1]);
            if (m == month && (sport == null || sport.equals(e[1]))) {
                cards.addView(card(i));
                n++;
            }
        }
        count.setText("共 " + n + " 場 · 示範資料，報名請以官方網站為準");
        if (n == 0) {
            TextView empty = new TextView(requireContext());
            empty.setText("這個月份沒有這類賽事");
            empty.setGravity(Gravity.CENTER);
            empty.setTextColor(Ui.color(requireContext(), R.color.text_secondary));
            empty.setPadding(0, Ui.dp(requireContext(), 24), 0, 0);
            cards.addView(empty);
        }
    }

    private View card(int index) {
        Context c = requireContext();
        String[] e = EVENTS[index];
        String[] ymd = e[0].split("-");
        Calendar cal = Calendar.getInstance();
        cal.set(Integer.parseInt(ymd[0]), Integer.parseInt(ymd[1]) - 1, Integer.parseInt(ymd[2]));

        LinearLayout card = new LinearLayout(c);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        int p = Ui.dp(c, 12);
        card.setPadding(p, p, p, p);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> startActivity(new Intent(c, EventDetailActivity.class)));

        // 日期方塊 / Date block
        LinearLayout date = new LinearLayout(c);
        date.setOrientation(LinearLayout.VERTICAL);
        date.setGravity(Gravity.CENTER_HORIZONTAL);
        date.setBackgroundResource(R.drawable.bg_box);
        date.setPadding(0, Ui.dp(c, 6), 0, Ui.dp(c, 6));
        date.addView(centered(Integer.parseInt(ymd[1]) + " 月", 11, false, R.color.text_secondary));
        date.addView(centered(String.valueOf(Integer.parseInt(ymd[2])), 22, true, R.color.text_primary));
        date.addView(centered(WEEKDAYS[cal.get(Calendar.DAY_OF_WEEK) - 1], 11, false, R.color.text_secondary));
        card.addView(date, new LinearLayout.LayoutParams(Ui.dp(c, 52), ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(c, 12), 0, Ui.dp(c, 8), 0);
        LinearLayout meta = new LinearLayout(c);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(c);
        dot.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(dot, Sports.color(e[1]));
        meta.addView(dot, new LinearLayout.LayoutParams(Ui.dp(c, 8), Ui.dp(c, 8)));
        TextView m = centered(Sports.label(e[1]) + " · " + e[3], 12, false, R.color.text_secondary);
        m.setPadding(Ui.dp(c, 6), 0, 0, 0);
        meta.addView(m);
        texts.addView(meta);
        TextView name = centered(e[2], 16, true, R.color.text_primary);
        name.setGravity(Gravity.START);
        name.setPadding(0, Ui.dp(c, 3), 0, 0);
        texts.addView(name);
        TextView reg = centered(e[4], 12, false, e[4].contains("截止") ? R.color.text_secondary : R.color.status_verified_text);
        reg.setGravity(Gravity.START);
        reg.setPadding(0, Ui.dp(c, 3), 0, 0);
        texts.addView(reg);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // 收藏 / Bookmark
        ImageButton bookmark = new ImageButton(c);
        boolean on = saved[index];
        bookmark.setImageResource(on ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
        bookmark.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(bookmark, on ? R.color.rarity_legendary_bg : R.color.background);
        Ui.tint(bookmark, on ? R.color.rarity_legendary : R.color.text_secondary);
        int bp = Ui.dp(c, 11);
        bookmark.setPadding(bp, bp, bp, bp);
        bookmark.setContentDescription((on ? "取消收藏 " : "收藏 ") + e[2]);
        bookmark.setOnClickListener(v -> {
            saved[index] = !saved[index];
            render();
        });
        card.addView(bookmark, new LinearLayout.LayoutParams(Ui.dp(c, 44), Ui.dp(c, 44)));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 10);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView centered(String s, int sp, boolean bold, int colorRes) {
        TextView t = new TextView(requireContext());
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(Ui.color(requireContext(), colorRes));
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }

    /** 測試用 / For tests */
    public boolean isSaved(int index) {
        return saved[index];
    }
}
