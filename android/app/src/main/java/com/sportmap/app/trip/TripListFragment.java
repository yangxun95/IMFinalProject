package com.sportmap.app.trip;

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

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.event.EventDetailActivity;
import com.sportmap.app.footprint.JournalActivity;

/**
 * 畫面 26 我的行程（工作包 I）：規劃新行程、即將出發（含天氣摘要與裝備進度）、已完成。目前是示範資料。
 * Screen 26: my trips (work package I): plan a trip, upcoming trips with weather and gear progress, and
 * completed trips. Demo data for now.
 */
public class TripListFragment extends Fragment {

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

        MaterialButton plan = (MaterialButton) LayoutInflater.from(c).inflate(R.layout.item_primary_button, list, false);
        plan.setId(R.id.btn_plan_new);
        plan.setText("規劃新行程");
        plan.setIconResource(R.drawable.ic_plus);
        plan.setOnClickListener(v -> startActivity(new Intent(c, TripPlanActivity.class)));
        list.addView(plan);

        list.addView(heading("即將出發"));
        list.addView(upcoming("合歡山主峰 雪季二訪", "HIKE", "和小美、大熊", "12/19 週六 05:00 出發 · 預計 " + TripPlanActivity.hhmm(5 * 60 + TripPlanActivity.walkingMinutes(4.4, 312) + 30) + " 下山",
                "已規劃", false, "晴時多雲 −2～8°C · 降雨 10%", "裝備 5/8", TripPlanActivity.class));
        list.addView(upcoming("淡水河岸半程馬拉松", "RUN", "自己", "2027/1/10 週日 06:30 起跑",
                "賽事", true, "預報 25 天後提供", "裝備 2/6", EventDetailActivity.class));

        list.addView(heading("已完成"));
        list.addView(done("七星山 主東峰", "10/04 · 2 時 30 分", "HIKE"));
        list.addView(done("太魯閣峽谷 騎車", "11/15 · 1 時 40 分", "BIKE"));
    }

    private TextView heading(String s) {
        TextView t = new TextView(requireContext());
        t.setText(s);
        t.setTextSize(14);
        t.setTextColor(Ui.color(requireContext(), R.color.text_secondary));
        t.setPadding(0, Ui.dp(requireContext(), 18), 0, 0);
        return t;
    }

    private View upcoming(String title, String sport, String with, String when, String tag, boolean isEvent,
                          String weather, String gear, Class<?> target) {
        Context c = requireContext();
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        int p = Ui.dp(c, 14);
        card.setPadding(p, p, p, p);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> startActivity(new Intent(c, target)));

        LinearLayout top = new LinearLayout(c);
        top.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(c);
        dot.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(dot, Sports.color(sport));
        top.addView(dot, new LinearLayout.LayoutParams(Ui.dp(c, 8), Ui.dp(c, 8)));
        TextView meta = small(Sports.label(sport) + " · " + with, R.color.text_secondary);
        meta.setPadding(Ui.dp(c, 6), 0, 0, 0);
        top.addView(meta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView tagView = small(tag, R.color.text_primary);
        if (isEvent) {
            tagView.setBackground(Ui.rounded(Ui.color(c, R.color.rarity_legendary_bg), Ui.dp(c, 10)));
            tagView.setTextColor(Ui.color(c, R.color.rarity_legendary));
        } else {
            Ui.verifyTag(tagView, true, tag);
        }
        tagView.setPadding(Ui.dp(c, 8), Ui.dp(c, 2), Ui.dp(c, 8), Ui.dp(c, 2));
        top.addView(tagView);
        card.addView(top);

        TextView t = small(title, R.color.text_primary);
        t.setTextSize(17);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, Ui.dp(c, 6), 0, 0);
        card.addView(t);
        TextView w = small(when, R.color.text_secondary);
        w.setTextSize(13);
        w.setPadding(0, Ui.dp(c, 2), 0, 0);
        card.addView(w);

        // 天氣摘要＋裝備進度 / Weather summary and gear progress
        LinearLayout box = new LinearLayout(c);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setBackgroundResource(R.drawable.bg_box);
        box.setPadding(Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10));
        ImageView sun = new ImageView(c);
        sun.setImageResource(R.drawable.ic_sun);
        Ui.tint(sun, R.color.status_backfill_dot);
        box.addView(sun, new LinearLayout.LayoutParams(Ui.dp(c, 22), Ui.dp(c, 22)));
        TextView wt = small(weather, R.color.text_primary);
        wt.setTextSize(13);
        wt.setPadding(Ui.dp(c, 10), 0, 0, 0);
        box.addView(wt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(small(gear, R.color.text_secondary));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(c, 10);
        card.addView(box, blp);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 10);
        card.setLayoutParams(lp);
        return card;
    }

    private View done(String title, String when, String sport) {
        Context c = requireContext();
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        android.graphics.drawable.GradientDrawable bg = Ui.rounded(0x00000000, Ui.dp(c, 14));
        bg.setStroke(Ui.dp(c, 1), Ui.color(c, R.color.border));
        row.setBackground(bg);
        row.setPadding(Ui.dp(c, 14), Ui.dp(c, 12), Ui.dp(c, 14), Ui.dp(c, 12));
        row.setClickable(true);
        row.setOnClickListener(v -> startActivity(new Intent(c, JournalActivity.class)));
        View dot = new View(c);
        dot.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(dot, Sports.color(sport));
        row.addView(dot, new LinearLayout.LayoutParams(Ui.dp(c, 8), Ui.dp(c, 8)));
        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(c, 12), 0, 0, 0);
        TextView t = small(title, R.color.text_primary);
        t.setTextSize(15);
        texts.addView(t);
        texts.addView(small(when, R.color.text_secondary));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(small("已寫日誌", R.color.status_verified_text));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 10);
        row.setLayoutParams(lp);
        return row;
    }

    private TextView small(String s, int colorRes) {
        TextView t = new TextView(requireContext());
        t.setText(s);
        t.setTextSize(12);
        t.setTextColor(Ui.color(requireContext(), colorRes));
        return t;
    }
}
