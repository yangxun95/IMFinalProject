package com.sportmap.app.event;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Rows;
import com.sportmap.app.common.ui.SimplePageActivity;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.trip.TripsActivity;

/**
 * 畫面 30 賽事詳情／完賽點亮（工作包 J）：組別、收藏與提醒、完賽點亮規則（示範可模擬完賽）。
 * 這是示範用賽事，不是真實活動。
 *
 * Screen 30: event detail and finisher check-in (work package J): divisions, bookmark and reminders, and the
 * finisher rule (with a demo "finish" toggle). This is a made-up demo event.
 */
public class EventDetailActivity extends SimplePageActivity {

    private static final String[][] DIVISIONS = {{"21K", "報名費 NT$900", "關門時間 3 小時 30 分"},
            {"10K", "報名費 NT$700", "關門時間 1 小時 40 分"}, {"5K", "報名費 NT$500", "適合第一次參賽"}};

    private int division = 0;
    private boolean finished = false;
    private LinearLayout divisionRow;
    private TextView divisionNote;
    private LinearLayout finishCard;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPageTitle("賽事詳情");

        LinearLayout meta = new LinearLayout(this);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(this);
        dot.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(dot, Sports.color("RUN"));
        meta.addView(dot, new LinearLayout.LayoutParams(Ui.dp(this, 8), Ui.dp(this, 8)));
        TextView m = text("路跑 · 新北市 · 示範資料", 12, false, R.color.text_secondary);
        m.setPadding(Ui.dp(this, 6), 0, 0, 0);
        meta.addView(m);
        content.addView(meta, matchWrap(4));
        content.addView(text("淡水河岸半程馬拉松", 24, true, R.color.text_primary), matchWrap(4));
        content.addView(text("2027/1/10 週日 06:30 起跑", 14, false, R.color.text_secondary), matchWrap(4));

        // 資訊 / Info
        LinearLayout info = Rows.card(this);
        String[][] rows = {{"地點", "新北市 淡水河岸自行車道（起終點：漁人碼頭）"}, {"報名期間", "即日起至 12/20，額滿為止"},
                {"名額", "3,000 人 · 已報名約 2,410 人"}, {"主辦", "示範用賽事，非真實活動"}};
        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                Rows.addDivider(info);
            }
            LinearLayout row = new LinearLayout(this);
            row.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
            row.addView(text(rows[i][0], 14, false, R.color.text_secondary), new LinearLayout.LayoutParams(Ui.dp(this, 72), ViewGroup.LayoutParams.WRAP_CONTENT));
            row.addView(text(rows[i][1], 14, false, R.color.text_primary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            info.addView(row);
        }
        content.addView(info);

        // 組別 / Divisions
        LinearLayout divisionCard = Rows.card(this);
        divisionCard.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        divisionCard.addView(text("組別", 15, true, R.color.text_primary));
        divisionRow = new LinearLayout(this);
        divisionRow.setId(R.id.row_divisions);
        divisionCard.addView(divisionRow, matchWrap(8));
        divisionNote = text("", 12, false, R.color.text_secondary);
        divisionCard.addView(divisionNote, matchWrap(8));
        content.addView(divisionCard);
        renderDivisions();

        // 收藏與提醒 / Bookmark and reminders
        LinearLayout reminders = Rows.card(this);
        Rows.addSwitch(reminders, "收藏這場賽事", null, true, on -> { });
        Rows.addSwitch(reminders, "報名截止前 3 天提醒我", null, true, on -> { });
        Rows.addSwitch(reminders, "賽前一天提醒我（含天氣）", null, true, on -> { });
        content.addView(reminders);

        // 完賽點亮 / Finisher check-in
        finishCard = Rows.card(this);
        finishCard.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        content.addView(finishCard);
        renderFinish();

        MaterialButton add = addBottomSecondary("加入我的行程", 1f);
        add.setOnClickListener(v -> startActivity(new Intent(this, TripsActivity.class)));
        MaterialButton official = addBottomPrimary("前往官方報名頁", 1f);
        official.setOnClickListener(v -> Toast.makeText(this, "示範賽事沒有官方網站", Toast.LENGTH_SHORT).show());
    }

    private void renderDivisions() {
        divisionRow.removeAllViews();
        for (int i = 0; i < DIVISIONS.length; i++) {
            final int index = i;
            boolean on = i == division;
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);
            GradientDrawable bg = Ui.rounded(Ui.color(this, on ? R.color.surface : R.color.background), Ui.dp(this, 14));
            bg.setStroke(Ui.dp(this, 2), Ui.color(this, on ? R.color.forest_dark : R.color.border));
            box.setBackground(bg);
            box.setContentDescription(DIVISIONS[i][0] + (on ? "，已選" : ""));
            TextView name = text(DIVISIONS[i][0], 15, true, R.color.text_primary);
            name.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView fee = text(DIVISIONS[i][1], 11, false, R.color.text_secondary);
            fee.setGravity(Gravity.CENTER_HORIZONTAL);
            box.addView(name);
            box.addView(fee);
            box.setOnClickListener(v -> {
                division = index;
                renderDivisions();
                renderFinish();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 56), 1f);
            if (i > 0) {
                lp.setMarginStart(Ui.dp(this, 6));
            }
            divisionRow.addView(box, lp);
        }
        divisionNote.setText(DIVISIONS[division][2]);
    }

    private void renderFinish() {
        finishCard.removeAllViews();
        finishCard.addView(text("完賽點亮", 15, true, R.color.text_primary));
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView badge = new ImageView(this);
        badge.setImageResource(R.drawable.ic_flag);
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        int ink = Ui.color(this, finished ? R.color.rarity_legendary : R.color.text_secondary);
        ring.setColor(Ui.color(this, finished ? R.color.rarity_legendary_bg : R.color.background));
        if (finished) {
            ring.setStroke(Ui.dp(this, 2), ink);
        } else {
            ring.setStroke(Ui.dp(this, 2), ink, Ui.dp(this, 4), Ui.dp(this, 3));
        }
        badge.setBackground(ring);
        badge.setImageTintList(android.content.res.ColorStateList.valueOf(ink));
        int p = Ui.dp(this, 14);
        badge.setPadding(p, p, p, p);
        row.addView(badge, new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 56)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(this, 12), 0, 0, 0);
        texts.addView(text("淡水河岸半馬 2027 完賽", 15, true, R.color.text_primary));
        texts.addView(text("賽事限定 · 只有這一天拿得到", 12, false, R.color.rarity_legendary));
        row.addView(texts);
        finishCard.addView(row, matchWrap(8));
        TextView rule = text("比賽當天在終點 200 m 內 GPS 打卡，或匯入 Strava／Garmin 紀錄且距離符合組別，就會點亮。", 13, false, R.color.text_secondary);
        rule.setLineSpacing(Ui.dp(this, 3), 1f);
        finishCard.addView(rule, matchWrap(10));
        if (finished) {
            TextView ok = text("完賽！" + DIVISIONS[division][0] + " 1:52:08，已點亮「淡水河岸」並獲得限定徽章。", 13, false, R.color.status_verified_text);
            ok.setId(R.id.text_finished);
            ok.setBackgroundResource(R.drawable.bg_note_verified);
            int np = Ui.dp(this, 12);
            ok.setPadding(np, Ui.dp(this, 10), np, Ui.dp(this, 10));
            finishCard.addView(ok, matchWrap(10));
        }
        MaterialButton demo = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        demo.setId(R.id.btn_demo_finish);
        demo.setText(finished ? "重新示範" : "示範：模擬完賽");
        demo.setTextColor(Ui.color(this, R.color.forest));
        demo.setStrokeColorResource(R.color.moss);
        demo.setCornerRadius(Ui.dp(this, 18));
        demo.setTextSize(13);
        demo.setOnClickListener(v -> {
            finished = !finished;
            renderFinish();
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 40));
        dlp.topMargin = Ui.dp(this, 10);
        finishCard.addView(demo, dlp);
    }
}
