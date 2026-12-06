package com.sportmap.app.footprint;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
 * 畫面 5 足跡時間軸（工作包 E）：年度回顧入口、去年今天、依月份排列的日誌。目前是示範資料。
 * Screen 5: footprints timeline (work package E): year review entry, on-this-day card,
 * journals grouped by month. Demo data for now.
 */
public class TimelineFragment extends Fragment {

    // 示範資料：日期、運動、地點、標題、距離、時間、額外數據、照片數、驗證方式
    // Demo data: date, sport, place, title, distance, time, extra, photo count, verification
    private static final String[][] ENTRIES = {
            {"2026-11-29", "RUN", "大佳河濱路跑", "週日晨跑，破 10K 個人紀錄", "10.5 km", "58 分", "配速 5'31\"", "2", "GPS"},
            {"2026-11-15", "BIKE", "太魯閣峽谷", "從新城騎到天祥", "18.6 km", "1 時 40 分", "+420 m", "9", "GPS"},
            {"2026-10-25", "BIKE", "日月潭環湖", "環湖一圈，風很大", "30.2 km", "2 時 15 分", "+260 m", "8", "照片驗證"},
            {"2026-10-04", "HIKE", "七星山", "主東峰連走", "4.1 km", "2 時 30 分", "+540 m", "6", "GPS"},
            {"2026-01-18", "HIKE", "合歡山主峰", "雪季登頂", "2.2 km", "1 時 48 分", "+312 m", "12", "GPS"},
    };

    private static final String[] WEEKDAYS = {"週日", "週一", "週二", "週三", "週四", "週五", "週六"};

    private LinearLayout list;
    private String sportFilter = null;   // null = 全部 / all

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_timeline, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        list = view.findViewById(R.id.list_entries);
        view.findViewById(R.id.card_year_review).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), YearReviewActivity.class)));

        ChipGroup chips = view.findViewById(R.id.chip_group_sport);
        addChip(chips, "全部", null, true);
        for (String sport : Sports.ORDER) {
            addChip(chips, Sports.label(sport), sport, false);
        }
        showEntries();
    }

    private void addChip(ChipGroup group, String label, String sport, boolean checked) {
        Chip chip = (Chip) LayoutInflater.from(requireContext()).inflate(R.layout.item_chip, group, false);
        chip.setText(label);
        chip.setChecked(checked);
        chip.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                sportFilter = sport;
                showEntries();
            }
        });
        group.addView(chip);
    }

    // 依篩選重建清單，月份變了就加月份標題 / Rebuild the list; add a month header when the month changes
    private void showEntries() {
        list.removeAllViews();
        String lastMonth = "";
        for (String[] e : ENTRIES) {
            if (sportFilter != null && !sportFilter.equals(e[1])) {
                continue;
            }
            String[] ymd = e[0].split("-");
            String month = ymd[0] + " 年 " + Integer.parseInt(ymd[1]) + " 月";
            if (!month.equals(lastMonth)) {
                lastMonth = month;
                TextView header = new TextView(requireContext());
                header.setText(month);
                header.setTextSize(14);
                header.setTextColor(Ui.color(requireContext(), R.color.text_secondary));
                header.setPadding(0, Ui.dp(requireContext(), 14), 0, 0);
                list.addView(header);
            }
            list.addView(entryView(e, ymd));
        }
        if (list.getChildCount() == 0) {
            TextView empty = new TextView(requireContext());
            empty.setText("還沒有這類運動的日誌");
            empty.setTextAppearance(R.style.TextAppearance_SportMap_Secondary);
            empty.setPadding(0, Ui.dp(requireContext(), 20), 0, 0);
            list.addView(empty);
        }
    }

    private View entryView(String[] e, String[] ymd) {
        View item = LayoutInflater.from(requireContext()).inflate(R.layout.item_journal_entry, list, false);
        Calendar c = Calendar.getInstance();
        c.set(Integer.parseInt(ymd[0]), Integer.parseInt(ymd[1]) - 1, Integer.parseInt(ymd[2]));
        ((TextView) item.findViewById(R.id.text_day)).setText(String.valueOf(Integer.parseInt(ymd[2])));
        ((TextView) item.findViewById(R.id.text_weekday)).setText(WEEKDAYS[c.get(Calendar.DAY_OF_WEEK) - 1]);
        Ui.tintBackground(item.findViewById(R.id.dot_sport), Sports.color(e[1]));
        ((TextView) item.findViewById(R.id.text_sport)).setText(Sports.label(e[1]));
        Ui.verifyTag(item.findViewById(R.id.text_verify), true, e[8]);
        ((TextView) item.findViewById(R.id.text_place)).setText(e[2]);
        ((TextView) item.findViewById(R.id.text_title)).setText(e[3]);
        ((TextView) item.findViewById(R.id.text_stats)).setText(e[4] + "    " + e[5] + "    " + e[6]);
        ((TextView) item.findViewById(R.id.text_photos)).setText(e[7] + " 張照片");
        item.setOnClickListener(v -> startActivity(new Intent(requireContext(), JournalActivity.class)
                .putExtra(JournalActivity.EXTRA_PLACE, e[2])));
        return item;
    }
}
