package com.sportmap.app.gamification;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.tabs.TabLayout;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 4 成就（工作包 G）：徽章、集章冊、稱號三個分頁。目前全部是示範資料。
 * Screen 4: achievements (work package G) with badges, stamp book and titles tabs. All demo data for now.
 */
public class AchievementsFragment extends Fragment {

    private LinearLayout content;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_achievements, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        content = view.findViewById(R.id.content);

        LinearLayout summary = view.findViewById(R.id.row_summary);
        addSummary(summary, "徽章", "14", "/ 60", true);
        addSummary(summary, "集章縣市", "6", "/ 22", false);
        addSummary(summary, "稱號", "4", "/ 18", false);

        TabLayout tabs = view.findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText("徽章"));
        tabs.addTab(tabs.newTab().setText("集章冊"));
        tabs.addTab(tabs.newTab().setText("稱號"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                showTab(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        showTab(0);
    }

    // 上方三格統計，第一格深色 / Three summary boxes, the first one dark
    private void addSummary(LinearLayout row, String label, String value, String total, boolean dark) {
        Context c = requireContext();
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundResource(dark ? R.drawable.bg_dark_card : R.drawable.bg_card);
        int pad = Ui.dp(c, 12);
        box.setPadding(pad, Ui.dp(c, 10), pad, Ui.dp(c, 10));
        TextView l = new TextView(c);
        l.setText(label);
        l.setTextSize(11);
        l.setTextColor(Ui.color(c, dark ? R.color.text_on_dark : R.color.text_secondary));
        TextView v = new TextView(c);
        v.setText(value + " " + total);
        v.setTextSize(18);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setTextColor(Ui.color(c, dark ? R.color.text_on_dark : R.color.text_primary));
        box.addView(l);
        box.addView(v);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (row.getChildCount() > 0) {
            lp.setMarginStart(Ui.dp(c, 8));
        }
        row.addView(box, lp);
    }

    private void showTab(int position) {
        // 切換分頁時淡入 / Fade in when switching tabs
        content.setAlpha(0f);
        content.animate().alpha(1f).setDuration(180).start();
        content.removeAllViews();
        if (position == 0) {
            showBadges();
        } else if (position == 1) {
            showStamps();
        } else {
            showTitles();
        }
    }

    // ===== 徽章 / Badges =====
    private void showBadges() {
        GridLayout grid = grid(3);
        // 名稱、稀有度、圖示、目前進度、目標 / name, rarity, icon, current, target
        Object[][] badges = {
                {"初次點亮", "普通", R.drawable.ic_pin_outline, 1, 1},
                {"百岳初登", "稀有", R.drawable.ic_mountain, 1, 1},
                {"雪季限定", "史詩", R.drawable.ic_snow, 1, 1},
                {"夜行者", "普通", R.drawable.ic_moon, 1, 1},
                {"北部制霸", "稀有", R.drawable.ic_star, 7, 10},
                {"環島騎士", "傳說", R.drawable.ic_bike, 3, 12},
                {"海洋之子", "稀有", R.drawable.ic_wave, 1, 5},
                {"晨跑達人", "普通", R.drawable.ic_sun, 12, 20},
                {"縣市旅人", "史詩", R.drawable.ic_pin_outline, 6, 22},
        };
        for (Object[] b : badges) {
            View tile = LayoutInflater.from(requireContext()).inflate(R.layout.item_badge_tile, grid, false);
            String rarity = (String) b[1];
            int current = (int) b[3];
            int target = (int) b[4];
            boolean done = current >= target;
            int ink = rarityInk(rarity);

            ImageView icon = tile.findViewById(R.id.image_icon);
            icon.setImageResource((int) b[2]);
            Ui.tint(icon, ink);
            // 已獲得：實線圓框＋稀有度底色；未獲得：虛線圓框 / Earned: solid ring with tint; not yet: dashed ring
            icon.setBackground(ring(Ui.color(requireContext(), done ? rarityBg(rarity) : R.color.background),
                    Ui.color(requireContext(), ink), !done));

            ((TextView) tile.findViewById(R.id.text_name)).setText((String) b[0]);
            TextView rarityText = tile.findViewById(R.id.text_rarity);
            rarityText.setText(rarity);
            rarityText.setTextColor(Ui.color(requireContext(), ink));
            ProgressBar progress = tile.findViewById(R.id.progress);
            progress.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.color(requireContext(), ink)));
            progress.setMax(target);
            progress.setProgress(current);
            ((TextView) tile.findViewById(R.id.text_progress)).setText(done ? "已獲得" : current + " / " + target);
            addToGrid(grid, tile);
        }
        content.addView(grid);
    }

    private int rarityInk(String rarity) {
        switch (rarity) {
            case "稀有": return R.color.rarity_rare;
            case "史詩": return R.color.rarity_epic;
            case "傳說": return R.color.rarity_legendary;
            default: return R.color.rarity_common;
        }
    }

    private int rarityBg(String rarity) {
        switch (rarity) {
            case "稀有": return R.color.rarity_rare_bg;
            case "史詩": return R.color.rarity_epic_bg;
            case "傳說": return R.color.rarity_legendary_bg;
            default: return R.color.rarity_common_bg;
        }
    }

    // ===== 集章冊 / Stamp book =====
    private void showStamps() {
        TextView hint = new TextView(requireContext());
        hint.setText("在縣市內任一地點打卡，就能蓋上該縣市的章。");
        hint.setTextAppearance(R.style.TextAppearance_SportMap_Secondary);
        hint.setPadding(0, 0, 0, Ui.dp(requireContext(), 10));
        content.addView(hint);

        GridLayout grid = grid(4);
        String[] counties = {"基隆", "台北", "新北", "桃園", "新竹市", "新竹縣", "苗栗", "台中", "彰化", "南投", "雲林",
                "嘉義市", "嘉義縣", "台南", "高雄", "屏東", "宜蘭", "花蓮", "台東", "澎湖", "金門", "連江"};
        // 已蓋章的縣市與日期（示範資料）/ Stamped counties and dates (demo data)
        java.util.Map<String, String> got = new java.util.HashMap<>();
        got.put("台北", "25.03");
        got.put("新北", "25.08");
        got.put("台中", "26.01");
        got.put("南投", "26.01");
        got.put("花蓮", "25.10");
        got.put("宜蘭", "24.07");
        float[] rotations = {-6f, 4f, -2f, 7f, -4f, 2f};
        for (int i = 0; i < counties.length; i++) {
            String date = got.get(counties[i]);
            boolean stamped = date != null;
            Context c = requireContext();
            LinearLayout stamp = new LinearLayout(c);
            stamp.setOrientation(LinearLayout.VERTICAL);
            stamp.setGravity(Gravity.CENTER);
            stamp.setBackground(ring(Ui.color(c, stamped ? R.color.status_backfill_bg : R.color.background),
                    Ui.color(c, stamped ? R.color.status_backfill_dot : R.color.switch_off), !stamped));
            stamp.setRotation(stamped ? rotations[i % rotations.length] : 0f);
            TextView name = new TextView(c);
            name.setGravity(Gravity.CENTER);
            name.setText(counties[i]);
            name.setTextSize(14);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setTextColor(Ui.color(c, stamped ? R.color.status_backfill_text : R.color.text_secondary));
            stamp.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            if (stamped) {
                TextView d = new TextView(c);
                d.setGravity(Gravity.CENTER);
                d.setText(date);
                d.setTextSize(10);
                d.setTextColor(Ui.color(c, R.color.status_backfill_text));
                stamp.addView(d, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            stamp.setContentDescription(counties[i] + (stamped ? "，已蓋章" : "，尚未蓋章"));
            addToGrid(grid, stamp);
            // 正方形：寬度算好後讓高度等於寬度 / Keep it square: height follows width
            stamp.post(() -> {
                ViewGroup.LayoutParams lp = stamp.getLayoutParams();
                lp.height = stamp.getWidth();
                stamp.setLayoutParams(lp);
            });
        }
        content.addView(grid);
    }

    // ===== 稱號 / Titles =====
    private void showTitles() {
        String[][] titles = {
                {"北台灣山友", "在北部登山點亮 5 個地點", "使用中"},
                {"雪地行者", "雪季在 3000 m 以上打卡", "已擁有"},
                {"破曉跑者", "清晨 6 點前路跑打卡 10 次", "已擁有"},
                {"環島騎士", "自行車點亮東西部各 6 個地點", "未解鎖"},
                {"南方海人", "在南部水上運動打卡 5 次", "未解鎖"},
        };
        Context c = requireContext();
        for (String[] t : titles) {
            View row = LayoutInflater.from(c).inflate(R.layout.item_title_row, content, false);
            boolean equipped = "使用中".equals(t[2]);
            boolean locked = "未解鎖".equals(t[2]);
            if (equipped) {
                row.setBackgroundResource(R.drawable.bg_card_selected);
            }
            TextView name = row.findViewById(R.id.text_name);
            name.setText(t[0]);
            name.setTextColor(Ui.color(c, locked ? R.color.text_secondary : R.color.text_primary));
            ((TextView) row.findViewById(R.id.text_condition)).setText(t[1]);
            TextView state = row.findViewById(R.id.text_state);
            state.setText(t[2]);
            if (equipped) {
                state.setBackgroundResource(R.drawable.bg_tag_verified);
                Ui.tintBackground(state, R.color.forest);
                state.setTextColor(Ui.color(c, R.color.text_on_dark));
            } else if (locked) {
                state.setBackgroundResource(R.drawable.bg_tag_sand);
                state.setTextColor(Ui.color(c, R.color.text_secondary));
            } else {
                Ui.verifyTag(state, true, t[2]);
            }
            content.addView(row);
        }
    }

    // ===== 共用 / Shared =====

    // 建立 N 欄的格子版面 / Create an N-column grid
    private GridLayout grid(int columns) {
        GridLayout grid = new GridLayout(requireContext());
        grid.setColumnCount(columns);
        grid.setUseDefaultMargins(false);
        return grid;
    }

    // 平均分配欄寬，格子間留 5dp / Equal column widths with 5dp gaps
    private void addToGrid(GridLayout grid, View child) {
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = 0;
        int m = Ui.dp(requireContext(), 5);
        lp.setMargins(m, m, m, m);
        grid.addView(child, lp);
    }

    // 圓框：dashed=true 時是虛線（未取得）/ Circle ring; dashed when not earned yet
    private GradientDrawable ring(int fill, int stroke, boolean dashed) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(fill);
        int w = Ui.dp(requireContext(), 2);
        if (dashed) {
            d.setStroke(w, stroke, Ui.dp(requireContext(), 4), Ui.dp(requireContext(), 3));
        } else {
            d.setStroke(w, stroke);
        }
        return d;
    }
}
