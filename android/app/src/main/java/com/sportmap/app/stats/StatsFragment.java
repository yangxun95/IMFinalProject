package com.sportmap.app.stats;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;

import java.util.Locale;

/**
 * 畫面 7 統計儀表板（工作包 F）：運動量、習慣分析、地區分布、進步趨勢。目前全部是示範資料。
 * 換成真資料時，每個 period 的 rows／kpi 都改成向後端查詢。
 *
 * Screen 7: stats dashboard (work package F): activity, habits, regions and trend. All demo data for now;
 * replace each period's rows / KPIs with backend queries.
 */
public class StatsFragment extends Fragment {

    // ===== 示範資料 / Demo data =====
    // 每期：標籤、每根長條的四種運動距離（登山、水上、路跑、自行車）、上一期總距離、比較字
    // Per period: labels, distance per sport per bar (hike, water, run, bike), previous total, comparison word
    private static final String[] PERIOD_IDS = {"week", "month", "year"};
    private static final String[] PERIOD_LABELS = {"週", "月", "年"};
    private static final String[] RANGES = {"11/23–11/29", "2026 年 11 月", "2026 年"};
    private static final String[] UNITS = {"", "", "月"};
    private static final String[][] BAR_LABELS = {
            {"一", "二", "三", "四", "五", "六", "日"},
            {"第1週", "第2週", "第3週", "第4週"},
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"}};
    private static final double[][][] ROWS = {
            {{0, 0, 0, 0}, {0, 0, 5, 0}, {0, 0, 0, 0}, {2, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 10.5, 0}},
            {{3, 0, 8, 10}, {0, 0, 10, 0}, {4, 0, 6, 19}, {2, 0, 6, 0}},
            {{8, 0, 22, 30}, {4, 0, 18, 0}, {10, 0, 25, 40}, {12, 0, 20, 35}, {9, 6, 24, 30}, {6, 14, 15, 20},
                    {5, 18, 10, 25}, {4, 16, 12, 30}, {10, 4, 20, 35}, {14, 0, 22, 48}, {9, 0, 30, 29}, {3, 0, 8, 0}}};
    private static final double[] PREV_DIST = {14, 84, 593};
    private static final String[] COMPARE = {"比上週", "比上月", "比去年"};
    // 時數、爬升、打卡次數（值、變化）/ Hours, climb, check-ins (value, change)
    private static final String[][][] KPI = {
            {{"2.8", "+0.6 h 比上週"}, {"140", "+40 m 比上週"}, {"3", "+1 次 比上週"}},
            {{"9.5", "-1.2 h 比上月"}, {"860", "-18% 比上月"}, {"8", "-2 次 比上月"}},
            {{"96", "+12% 比去年"}, {"7,820", "+25% 比去年"}, {"86", "+21 次 比去年"}}};

    private static final String[] DAYS = {"一", "二", "三", "四", "五", "六", "日"};
    private static final String[] SLOTS = {"清晨", "上午", "下午", "晚上"};
    private static final int[][] HEAT = {{1, 0, 1, 2, 0, 6, 9}, {0, 1, 0, 0, 1, 5, 4}, {0, 0, 1, 0, 0, 3, 2}, {3, 2, 4, 1, 2, 0, 0}};
    // 熱度圖用單一綠色由淺到深 / Heatmap uses one green hue from light to dark
    private static final int[] RAMP = {0xFFEEEAE0, 0xFFC9DDC6, 0xFF8FBF92, 0xFF4F9659, 0xFF2E6B3A};

    private static final String[][] REGIONS = {{"台北", "18"}, {"南投", "11"}, {"花蓮", "7"}, {"新北", "6"}, {"台中", "4"}, {"宜蘭", "2"}};
    private static final String[] PACE_LABELS = {"6月", "7月", "8月", "9月", "10月", "11月"};
    private static final double[] PACE = {365, 358, 350, 344, 338, 331};

    private int period = 2;   // 預設「年」/ Default: year
    private View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        root = view;
        ChipGroup periods = view.findViewById(R.id.chip_group_period);
        for (int i = 0; i < PERIOD_IDS.length; i++) {
            final int index = i;
            Chip chip = (Chip) LayoutInflater.from(requireContext()).inflate(R.layout.item_chip, periods, false);
            chip.setText(PERIOD_LABELS[i]);
            chip.setChecked(i == period);
            chip.setOnCheckedChangeListener((b, checked) -> {
                if (checked) {
                    period = index;
                    showPeriod();
                }
            });
            periods.addView(chip);
        }

        buildLegend(view.findViewById(R.id.group_legend));
        buildHeatmap(view.findViewById(R.id.grid_heat));
        buildRegions(view.findViewById(R.id.list_regions));
        buildPace();
        view.findViewById(R.id.link_unlit).setOnClickListener(v ->
                ((BottomNavigationView) requireActivity().findViewById(R.id.bottom_nav)).setSelectedItemId(R.id.nav_map));

        StackedBarChartView bars = view.findViewById(R.id.chart_bars);
        bars.setOnBarSelectedListener(this::showBarDetail);
        showPeriod();
    }

    // ===== 期間切換：指標、長條圖、比例 / Period change: KPIs, bars, share =====
    private void showPeriod() {
        double[][] rows = ROWS[period];
        double dist = 0;
        for (double[] r : rows) {
            dist += StackedBarChartView.total(r);
        }
        ((TextView) root.findViewById(R.id.text_range)).setText(RANGES[period] + " · 示範資料");

        // 指標 / KPIs
        GridLayout grid = root.findViewById(R.id.grid_kpi);
        grid.removeAllViews();
        long change = Math.round((dist - PREV_DIST[period]) / PREV_DIST[period] * 100);
        addKpi(grid, "總距離", formatKm(dist), "km", (change >= 0 ? "+" : "") + change + "% " + COMPARE[period]);
        addKpi(grid, "運動時數", KPI[period][0][0], "小時", KPI[period][0][1]);
        addKpi(grid, "累積爬升", KPI[period][1][0], "m", KPI[period][1][1]);
        addKpi(grid, "打卡次數", KPI[period][2][0], "次", KPI[period][2][1]);

        // 長條圖：預設選最後一根有資料的 / Bars: select the last bar that has data
        int last = 0;
        for (int i = 0; i < rows.length; i++) {
            if (StackedBarChartView.total(rows[i]) > 0) {
                last = i;
            }
        }
        StackedBarChartView bars = root.findViewById(R.id.chart_bars);
        bars.setData(BAR_LABELS[period], rows, last);
        showBarDetail(last);

        showShare(rows, dist);
    }

    private static String formatKm(double km) {
        return km == Math.floor(km) ? String.format(Locale.US, "%,d", (long) km) : String.format(Locale.US, "%.1f", km);
    }

    private void addKpi(GridLayout grid, String label, String value, String unit, String delta) {
        View card = LayoutInflater.from(requireContext()).inflate(R.layout.item_kpi, grid, false);
        ((TextView) card.findViewById(R.id.text_label)).setText(label);
        SpannableStringBuilder v = new SpannableStringBuilder(value + " " + unit);
        v.setSpan(new android.text.style.AbsoluteSizeSpan(13, true), value.length(), v.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        v.setSpan(new StyleSpan(Typeface.NORMAL), value.length(), v.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((TextView) card.findViewById(R.id.text_value)).setText(v);
        ((TextView) card.findViewById(R.id.text_delta)).setText(delta);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = 0;
        int m = Ui.dp(requireContext(), 5);
        lp.setMargins(grid.getChildCount() % 2 == 0 ? 0 : m, m, grid.getChildCount() % 2 == 0 ? m : 0, m);
        grid.addView(card, lp);
    }

    // 長條上方的說明：選到哪根就顯示那根的細項 / Detail box above the bars for the selected bar
    private void showBarDetail(int index) {
        double[] r = ROWS[period][index];
        ((TextView) root.findViewById(R.id.text_bar_title)).setText(
                BAR_LABELS[period][index] + UNITS[period] + " · 共 " + formatKm(StackedBarChartView.total(r)) + " km");
        StringBuilder body = new StringBuilder();
        for (int j = 0; j < 4; j++) {
            if (j > 0) {
                body.append("　");
            }
            body.append(Sports.label(Sports.ORDER[j])).append(" ").append(formatKm(r[j]));
        }
        ((TextView) root.findViewById(R.id.text_bar_body)).setText(body);
    }

    // 圖例：運動色小方塊＋名稱（文字用文字色）/ Legend: sport swatch + name in text color
    private void buildLegend(ChipGroup group) {
        for (String sport : Sports.ORDER) {
            group.addView(swatchLabel(sport, Sports.label(sport), 12));
        }
    }

    private TextView swatchLabel(String sport, String text, int sizeSp) {
        Context c = requireContext();
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(sizeSp);
        t.setTextColor(Ui.color(c, R.color.text_primary));
        GradientDrawable sw = new GradientDrawable();
        sw.setColor(Ui.color(c, Sports.color(sport)));
        sw.setCornerRadius(Ui.dp(c, 3));
        int s = Ui.dp(c, 10);
        sw.setSize(s, s);
        t.setCompoundDrawablesRelativeWithIntrinsicBounds(sw, null, null, null);
        t.setCompoundDrawablePadding(Ui.dp(c, 5));
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    // 運動類型比例：一條 100% 長條＋下面四欄百分比 / Share: one 100% bar plus four percentage columns
    private void showShare(double[][] rows, double dist) {
        Context c = requireContext();
        LinearLayout bar = root.findViewById(R.id.bar_share);
        LinearLayout legend = root.findViewById(R.id.row_share_legend);
        bar.removeAllViews();
        legend.removeAllViews();
        StringBuilder aria = new StringBuilder("運動類型比例：");
        for (int j = 0; j < 4; j++) {
            double sum = 0;
            for (double[] r : rows) {
                sum += r[j];
            }
            long pct = Math.round(dist == 0 ? 0 : sum / dist * 100);
            String sport = Sports.ORDER[j];
            aria.append(Sports.label(sport)).append(" ").append(pct).append("%、");
            if (pct > 0) {
                View seg = new View(c);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(Ui.color(c, Sports.color(sport)));
                bg.setCornerRadius(Ui.dp(c, 4));
                seg.setBackground(bg);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, pct);
                if (bar.getChildCount() > 0) {
                    lp.setMarginStart(Ui.dp(c, 2));
                }
                bar.addView(seg, lp);
            }
            LinearLayout col = new LinearLayout(c);
            col.setOrientation(LinearLayout.VERTICAL);
            col.addView(swatchLabel(sport, Sports.label(sport), 12));
            TextView p = new TextView(c);
            p.setText(pct + "%");
            p.setTextSize(16);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextColor(Ui.color(c, R.color.text_primary));
            col.addView(p);
            legend.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        bar.setContentDescription(aria.toString());

        SpannableStringBuilder s = new SpannableStringBuilder("你最常在週日清晨運動，平均每月打卡 7.2 次。");
        int a = 4;
        int b = 8;
        s.setSpan(new StyleSpan(Typeface.BOLD), a, b, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        s.setSpan(new ForegroundColorSpan(Ui.color(c, R.color.text_primary)), a, b, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((TextView) root.findViewById(R.id.text_habit_summary)).setText(s);
    }

    // 星期 × 時段 熱度圖 / Weekday × time-of-day heatmap
    private void buildHeatmap(GridLayout grid) {
        Context c = requireContext();
        grid.addView(heatText("", false), heatParams(true));
        for (String d : DAYS) {
            TextView t = heatText(d, false);
            t.setGravity(Gravity.CENTER);
            grid.addView(t, heatParams(false));
        }
        for (int s = 0; s < SLOTS.length; s++) {
            grid.addView(heatText(SLOTS[s], false), heatParams(true));
            for (int d = 0; d < 7; d++) {
                int v = HEAT[s][d];
                int level = Math.min(4, (int) Math.ceil(v / 2.0));
                TextView cell = heatText(v == 0 ? "" : String.valueOf(v), true);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(RAMP[level]);
                bg.setCornerRadius(Ui.dp(c, 4));
                cell.setBackground(bg);
                cell.setTextColor(level >= 3 ? Ui.color(c, R.color.text_on_dark) : Ui.color(c, R.color.text_primary));
                cell.setContentDescription("週" + DAYS[d] + SLOTS[s] + " " + v + " 次");
                GridLayout.LayoutParams lp = heatParams(false);
                lp.height = Ui.dp(c, 26);
                grid.addView(cell, lp);
            }
        }
    }

    private TextView heatText(String text, boolean cell) {
        TextView t = new TextView(requireContext());
        t.setText(text);
        t.setTextSize(11);
        t.setTextColor(Ui.color(requireContext(), R.color.text_secondary));
        t.setGravity(cell ? Gravity.CENTER : Gravity.CENTER_VERTICAL);
        return t;
    }

    private GridLayout.LayoutParams heatParams(boolean labelColumn) {
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED),
                labelColumn ? GridLayout.spec(GridLayout.UNDEFINED) : GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = labelColumn ? Ui.dp(requireContext(), 36) : 0;
        int m = Ui.dp(requireContext(), 1.5f);
        lp.setMargins(m, m, m, m);
        return lp;
    }

    // 縣市造訪次數排行（單一顏色）/ County visit ranking (single color)
    private void buildRegions(LinearLayout list) {
        Context c = requireContext();
        int max = Integer.parseInt(REGIONS[0][1]);
        for (String[] r : REGIONS) {
            LinearLayout row = new LinearLayout(c);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, Ui.dp(c, 4), 0, Ui.dp(c, 4));
            TextView name = new TextView(c);
            name.setText(r[0]);
            name.setTextSize(13);
            name.setTextColor(Ui.color(c, R.color.text_primary));
            row.addView(name, new LinearLayout.LayoutParams(Ui.dp(c, 40), ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout track = new LinearLayout(c);
            View fill = new View(c);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Ui.color(c, R.color.forest));
            float rad = Ui.dp(c, 4);
            bg.setCornerRadii(new float[]{0, 0, rad, rad, rad, rad, 0, 0});
            fill.setBackground(bg);
            int n = Integer.parseInt(r[1]);
            track.addView(fill, new LinearLayout.LayoutParams(0, Ui.dp(c, 14), n));
            track.addView(new View(c), new LinearLayout.LayoutParams(0, Ui.dp(c, 14), max - n));
            row.addView(track, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView count = new TextView(c);
            count.setText(r[1]);
            count.setTextSize(15);
            count.setTypeface(Typeface.DEFAULT_BOLD);
            count.setTextColor(Ui.color(c, R.color.text_primary));
            count.setGravity(Gravity.END);
            row.addView(count, new LinearLayout.LayoutParams(Ui.dp(c, 32), ViewGroup.LayoutParams.WRAP_CONTENT));
            list.addView(row);
        }
    }

    // 配速折線：點資料點會更新上方說明 / Pace line: tapping a point updates the caption
    private void buildPace() {
        LineChartView chart = root.findViewById(R.id.chart_pace);
        chart.setOnPointSelectedListener(this::showPace);
        chart.setData(PACE_LABELS, PACE, 325, 370, "5'25\"", "6'10\"", PACE.length - 1);
        showPace(PACE.length - 1);
    }

    private void showPace(int index) {
        SpannableStringBuilder s = new SpannableStringBuilder(PACE_LABELS[index] + " 平均配速 " + formatPace(PACE[index]) + " /km");
        s.setSpan(new StyleSpan(Typeface.BOLD), 0, PACE_LABELS[index].length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((TextView) root.findViewById(R.id.text_pace)).setText(s);
    }

    private static String formatPace(double seconds) {
        int s = (int) seconds;
        return (s / 60) + "'" + String.format(Locale.US, "%02d", s % 60) + "\"";
    }
}
