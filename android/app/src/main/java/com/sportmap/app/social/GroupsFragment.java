package com.sportmap.app.social;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 11 揪團列表（工作包 H）：發起揪團、依運動篩選、揪團卡片（點了看詳情）。目前是示範資料。
 * Screen 11: group-up list (work package H): create button, sport filter, cards that open the detail.
 * Demo data for now.
 */
public class GroupsFragment extends Fragment {

    // 示範資料：運動、標題、時間、集合點、難度、發起人、已報名、上限
    // Demo data: sport, title, time, meeting point, level, host, joined, limit
    private static final String[][] GROUPS = {
            {"HIKE", "12/14 七星山日出團", "12/14 週日 04:30", "小油坑停車場", "新手友善", "阿哲", "6", "10"},
            {"RUN", "大佳河濱週六晨跑 10K", "12/13 週六 06:00", "大佳河濱公園入口", "配速 6 分", "小美", "9", "15"},
            {"BIKE", "日月潭環湖慢騎", "12/20 週六 08:00", "向山遊客中心", "中等", "阿凱", "12", "12"},
            {"WATER", "小琉球浮潛一日團", "12/27 週六 09:00", "東港碼頭", "需會游泳", "Mia", "3", "8"},
    };

    private LinearLayout cards;
    private String sportFilter = null;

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

        MaterialButton create = (MaterialButton) LayoutInflater.from(c).inflate(R.layout.item_primary_button, list, false);
        create.setId(R.id.btn_create_group);
        create.setText("發起揪團");
        create.setIconResource(R.drawable.ic_plus);
        create.setOnClickListener(v -> startActivity(new Intent(c, GroupCreateActivity.class)));
        list.addView(create);

        HorizontalScrollView scroll = new HorizontalScrollView(c);
        scroll.setHorizontalScrollBarEnabled(false);
        ChipGroup chips = new ChipGroup(c);
        chips.setSingleSelection(true);
        chips.setSelectionRequired(true);
        chips.setSingleLine(true);
        chips.setChipSpacingHorizontal(Ui.dp(c, 8));
        addChip(chips, "全部", null, true);
        for (String sport : Sports.ORDER) {
            addChip(chips, Sports.label(sport), sport, false);
        }
        scroll.addView(chips);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = Ui.dp(c, 8);
        list.addView(scroll, scrollLp);

        cards = new LinearLayout(c);
        cards.setId(R.id.list_groups);
        cards.setOrientation(LinearLayout.VERTICAL);
        list.addView(cards);
        renderCards();
    }

    private void addChip(ChipGroup group, String label, String sport, boolean checked) {
        Chip chip = (Chip) LayoutInflater.from(requireContext()).inflate(R.layout.item_chip, group, false);
        chip.setText(label);
        chip.setChecked(checked);
        if (sport != null) {
            chip.setChipIconResource(R.drawable.bg_circle);
            chip.setChipIconTint(android.content.res.ColorStateList.valueOf(Ui.color(requireContext(), Sports.color(sport))));
            chip.setChipIconSize(Ui.dp(requireContext(), 8));
            chip.setChipIconVisible(true);
        }
        chip.setOnCheckedChangeListener((b, isChecked) -> {
            if (isChecked) {
                sportFilter = sport;
                renderCards();
            }
        });
        group.addView(chip);
    }

    private void renderCards() {
        cards.removeAllViews();
        for (String[] g : GROUPS) {
            if (sportFilter == null || sportFilter.equals(g[0])) {
                cards.addView(card(g));
            }
        }
    }

    private View card(String[] g) {
        Context c = requireContext();
        int joined = Integer.parseInt(g[6]);
        int limit = Integer.parseInt(g[7]);
        boolean full = joined >= limit;

        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        int p = Ui.dp(c, 14);
        card.setPadding(p, p, p, p);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> startActivity(new Intent(c, GroupDetailActivity.class)));

        // 運動 · 難度 ＋ 狀態標籤 / Sport · level plus status tag
        LinearLayout top = new LinearLayout(c);
        top.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(c);
        dot.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(dot, Sports.color(g[0]));
        top.addView(dot, new LinearLayout.LayoutParams(Ui.dp(c, 8), Ui.dp(c, 8)));
        TextView sport = small(Sports.label(g[0]) + " · " + g[4], R.color.text_secondary);
        sport.setPadding(Ui.dp(c, 6), 0, 0, 0);
        top.addView(sport, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView status = small(full ? "已額滿" : "報名中", R.color.text_primary);
        if (full) {
            status.setBackgroundResource(R.drawable.bg_tag_sand);
            status.setTextColor(Ui.color(c, R.color.text_secondary));
        } else {
            Ui.verifyTag(status, true, "報名中");
        }
        status.setPadding(Ui.dp(c, 8), Ui.dp(c, 2), Ui.dp(c, 8), Ui.dp(c, 2));
        top.addView(status);
        card.addView(top);

        TextView title = new TextView(c);
        title.setText(g[1]);
        title.setTextSize(17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Ui.color(c, R.color.text_primary));
        title.setPadding(0, Ui.dp(c, 6), 0, 0);
        card.addView(title);
        TextView when = small(g[2] + " · " + g[3], R.color.text_secondary);
        when.setTextSize(13);
        when.setPadding(0, Ui.dp(c, 4), 0, 0);
        card.addView(when);

        // 發起人＋人數進度 / Host and sign-up progress
        LinearLayout bottom = new LinearLayout(c);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(0, Ui.dp(c, 10), 0, 0);
        bottom.addView(Ui.avatar(c, g[5], DemoData.avatarColor(g[5]), 28, 0));
        TextView host = small(g[5] + " 發起", R.color.text_primary);
        host.setTextSize(13);
        host.setPadding(Ui.dp(c, 8), 0, 0, 0);
        bottom.addView(host, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout progress = FeedFragment.progressRow(c, joined, limit, false);
        bottom.addView(progress, new LinearLayout.LayoutParams(Ui.dp(c, 130), ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(bottom);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 12);
        card.setLayoutParams(lp);
        card.setContentDescription(g[1] + "，" + (full ? "已額滿" : "報名中") + "，" + joined + " / " + limit + " 人");
        return card;
    }

    private TextView small(String s, int colorRes) {
        TextView t = new TextView(requireContext());
        t.setText(s);
        t.setTextSize(12);
        t.setTextColor(Ui.color(requireContext(), colorRes));
        return t;
    }
}
