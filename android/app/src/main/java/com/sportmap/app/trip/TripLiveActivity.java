package com.sportmap.app.trip;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.R;
import com.sportmap.app.checkin.CheckInActivity;
import com.sportmap.app.common.ui.BaseActivity;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.footprint.JournalActivity;

import java.util.Locale;

/**
 * 畫面 28 行進中：安全分享與逾時提醒（工作包 I）。
 * 狀態：行進中 → 超過預計下山時間（30 分鐘倒數）→ 已通知緊急聯絡人 → 平安結束。
 * 「示範」按鈕可以直接跳到下一個狀態，開會展示用。真正的定位分享與通知由工作包 I 接後端。
 *
 * Screen 28: on trip, safety sharing and overdue alerts (work package I).
 * States: active → overdue (30-minute countdown) → emergency contact notified → safely finished.
 * "示範" buttons jump to the next state for demos; package I connects real sharing and notifications.
 */
public class TripLiveActivity extends BaseActivity {

    public enum Mode { ACTIVE, OVERDUE, NOTIFIED, SAFE }

    private static final int COUNTDOWN_SECONDS = 30 * 60;

    private Mode mode = Mode.ACTIVE;
    private boolean sos = false;
    private int secondsLeft = COUNTDOWN_SECONDS;
    private LinearLayout content;
    private TextView countdown;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // 每秒倒數一次 / Tick once per second
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (mode == Mode.OVERDUE && secondsLeft > 0) {
                secondsLeft--;
                if (countdown != null) {
                    countdown.setText(format(secondsLeft));
                }
                handler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_live);
        content = findViewById(R.id.live_content);
        render();
    }

    private void setMode(Mode newMode) {
        mode = newMode;
        handler.removeCallbacks(tick);
        if (mode == Mode.OVERDUE) {
            secondsLeft = COUNTDOWN_SECONDS;
            handler.postDelayed(tick, 1000);
        }
        TransitionManager.beginDelayedTransition(findViewById(R.id.live_root), new Fade().setDuration(180));
        render();
    }

    private static String format(int seconds) {
        return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60);
    }

    private void render() {
        // 分享狀態標籤 / Sharing status chip
        TextView status = findViewById(R.id.text_share_status);
        boolean sharing = mode != Mode.SAFE;
        status.setText(sharing ? "● 位置分享中" : "已停止分享");
        int bg = mode == Mode.ACTIVE ? R.color.forest : sharing ? R.color.status_emergency : R.color.text_secondary;
        status.setBackground(Ui.rounded(Ui.color(this, bg), Ui.dp(this, 16)));

        content.removeAllViews();
        countdown = null;
        switch (mode) {
            case ACTIVE: renderActive(); break;
            case OVERDUE: renderOverdue(); break;
            case NOTIFIED: renderNotified(); break;
            default: renderSafe(); break;
        }
    }

    private void renderActive() {
        int back = TripPlanActivity.walkingMinutes(4.4, 312) + 30 + 5 * 60;
        content.addView(text("行進中 · 合歡山主峰", 12, false, R.color.text_secondary));
        content.addView(text("預計 " + TripPlanActivity.hhmm(back) + " 下山，還有 1 時 20 分", 22, true, R.color.text_primary), wrap(2));
        LinearLayout stats = new LinearLayout(this);
        String[][] s = {{"已出發", "1:25"}, {"已走", "2.6 km"}, {"海拔", "3,402 m"}};
        for (String[] item : s) {
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER_HORIZONTAL);
            box.setBackgroundResource(R.drawable.bg_card);
            box.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            TextView l = text(item[0], 11, false, R.color.text_secondary);
            l.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView v = text(item[1], 16, true, R.color.text_primary);
            v.setGravity(Gravity.CENTER_HORIZONTAL);
            box.addView(l);
            box.addView(v);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
            stats.addView(box, lp);
        }
        content.addView(stats, wrap(12));
        TextView info = text("媽媽 正在查看你的位置 · 最後更新 1 分鐘前\n小美、大熊 在你附近 50 m 內", 13, false, R.color.text_primary);
        info.setBackgroundResource(R.drawable.bg_card);
        info.setLineSpacing(Ui.dp(this, 4), 1f);
        int p = Ui.dp(this, 14);
        info.setPadding(p, Ui.dp(this, 12), p, Ui.dp(this, 12));
        content.addView(info, wrap(12));

        MaterialButton checkIn = primary("到達山頂，打卡", R.color.forest_dark);
        checkIn.setOnClickListener(v -> startActivity(new Intent(this, CheckInActivity.class)));
        content.addView(checkIn, buttonParams(12));
        LinearLayout row = new LinearLayout(this);
        MaterialButton safe = outlined("已平安下山");
        safe.setOnClickListener(v -> setMode(Mode.SAFE));
        row.addView(safe, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f));
        MaterialButton help = primary("緊急求救", R.color.status_emergency);
        help.setId(R.id.btn_sos);
        help.setOnClickListener(v -> {
            sos = true;
            setMode(Mode.NOTIFIED);
        });
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f);
        hlp.setMarginStart(Ui.dp(this, 10));
        row.addView(help, hlp);
        content.addView(row, wrap(10));
        MaterialButton demo = demoButton("示範：模擬超過預計下山時間");
        demo.setId(R.id.btn_demo_overdue);
        demo.setOnClickListener(v -> setMode(Mode.OVERDUE));
        content.addView(demo, buttonParams(10));
    }

    private void renderOverdue() {
        LinearLayout alert = new LinearLayout(this);
        alert.setOrientation(LinearLayout.VERTICAL);
        alert.setBackground(Ui.rounded(Ui.color(this, R.color.status_backfill_bg), Ui.dp(this, 16)));
        int p = Ui.dp(this, 16);
        alert.setPadding(p, p, p, p);
        alert.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
        int back = TripPlanActivity.walkingMinutes(4.4, 312) + 30 + 5 * 60;
        alert.addView(text("已超過預計下山時間 " + TripPlanActivity.hhmm(back), 13, true, R.color.status_backfill_text));
        alert.addView(text("你還好嗎？", 22, true, R.color.status_backfill_text), wrap(4));
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.addView(text("如果 ", 14, false, R.color.status_backfill_text));
        countdown = text(format(secondsLeft), 18, true, R.color.status_backfill_text);
        countdown.setId(R.id.text_countdown);
        line.addView(countdown);
        line.addView(text(" 內沒有回應，", 14, false, R.color.status_backfill_text));
        alert.addView(line, wrap(6));
        alert.addView(text("會把你最後的位置傳給緊急聯絡人 媽媽。", 14, false, R.color.status_backfill_text));
        content.addView(alert);

        MaterialButton fine = primary("我很平安，結束行程", R.color.forest_dark);
        fine.setOnClickListener(v -> setMode(Mode.SAFE));
        content.addView(fine, buttonParams(12));
        MaterialButton extend = outlined("還在路上，延長 30 分鐘");
        extend.setOnClickListener(v -> setMode(Mode.ACTIVE));
        content.addView(extend, buttonParams(10));
        MaterialButton help = primary("我需要幫助", R.color.status_emergency);
        help.setOnClickListener(v -> {
            sos = true;
            setMode(Mode.NOTIFIED);
        });
        content.addView(help, buttonParams(10));
        MaterialButton demo = demoButton("示範：跳到 30 分鐘後");
        demo.setId(R.id.btn_demo_timeout);
        demo.setOnClickListener(v -> {
            sos = false;
            setMode(Mode.NOTIFIED);
        });
        content.addView(demo, buttonParams(10));
    }

    private void renderNotified() {
        LinearLayout alert = new LinearLayout(this);
        alert.setOrientation(LinearLayout.VERTICAL);
        alert.setBackground(Ui.rounded(Ui.color(this, R.color.status_emergency), Ui.dp(this, 16)));
        int p = Ui.dp(this, 16);
        alert.setPadding(p, p, p, p);
        alert.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
        alert.addView(text(sos ? "你按下了緊急求救" : "30 分鐘內沒有回應", 13, true, R.color.text_on_dark));
        TextView title = text("已通知 媽媽", 20, true, R.color.text_on_dark);
        title.setId(R.id.text_notified);
        alert.addView(title, wrap(4));
        TextView detail = text("傳送了最後位置 24.1425, 121.2710（08:47），並持續每 5 分鐘更新。", 14, false, R.color.text_on_dark);
        detail.setLineSpacing(Ui.dp(this, 3), 1f);
        alert.addView(detail, wrap(6));
        content.addView(alert);
        TextView rescue = text("山區救援請撥 119（手機沒訊號時可撥 112）\n最近的登山口：松雪樓，距離約 1.2 km", 13, false, R.color.text_primary);
        rescue.setBackgroundResource(R.drawable.bg_card);
        rescue.setLineSpacing(Ui.dp(this, 4), 1f);
        rescue.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        content.addView(rescue, wrap(12));
        MaterialButton safe = primary("我已平安，通知 媽媽", R.color.forest_dark);
        safe.setOnClickListener(v -> setMode(Mode.SAFE));
        content.addView(safe, buttonParams(12));
    }

    private void renderSafe() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(0, Ui.dp(this, 10), 0, 0);
        ImageView check = new ImageView(this);
        check.setImageResource(R.drawable.ic_check);
        check.setBackgroundResource(R.drawable.bg_circle);
        Ui.tint(check, R.color.forest_dark);
        int p = Ui.dp(this, 18);
        check.setPadding(p, p, p, p);
        col.addView(check, new LinearLayout.LayoutParams(Ui.dp(this, 72), Ui.dp(this, 72)));
        TextView title = text("行程結束，平安下山", 22, true, R.color.text_primary);
        title.setId(R.id.text_trip_done);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        col.addView(title, wrap(12));
        TextView sub = text("已停止分享位置，並通知 媽媽 你已平安。", 14, false, R.color.text_secondary);
        sub.setGravity(Gravity.CENTER_HORIZONTAL);
        col.addView(sub, wrap(6));
        content.addView(col);
        MaterialButton journal = primary("寫這次的日誌", R.color.forest_dark);
        journal.setOnClickListener(v -> startActivity(new Intent(this, JournalActivity.class)));
        content.addView(journal, buttonParams(18));
        TextView again = text("重新示範", 14, true, R.color.forest);
        again.setGravity(Gravity.CENTER);
        again.setMinHeight(Ui.dp(this, 44));
        again.setOnClickListener(v -> {
            sos = false;
            setMode(Mode.ACTIVE);
        });
        content.addView(again, wrap(6));
    }

    // ===== 小工具 / Helpers =====

    private TextView text(String s, int sp, boolean bold, int colorRes) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(Ui.color(this, colorRes));
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }

    private LinearLayout.LayoutParams wrap(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, topDp);
        return lp;
    }

    private LinearLayout.LayoutParams buttonParams(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 52));
        lp.topMargin = Ui.dp(this, topDp);
        return lp;
    }

    private MaterialButton primary(String label, int colorRes) {
        MaterialButton b = (MaterialButton) getLayoutInflater().inflate(R.layout.item_primary_button, content, false);
        b.setText(label);
        b.setTextSize(15);
        b.setBackgroundTintList(ColorStateList.valueOf(Ui.color(this, colorRes)));
        return b;
    }

    private MaterialButton outlined(String label) {
        MaterialButton b = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        b.setText(label);
        b.setTextSize(15);
        b.setTextColor(Ui.color(this, R.color.forest));
        b.setStrokeColorResource(R.color.forest);
        b.setCornerRadius(Ui.dp(this, 26));
        return b;
    }

    // 示範用按鈕（虛線框）/ Demo-only button (dashed look)
    private MaterialButton demoButton(String label) {
        MaterialButton b = outlined(label);
        b.setTextSize(13);
        b.setStrokeColorResource(R.color.moss);
        return b;
    }

    /** 測試用 / For tests */
    public Mode getMode() {
        return mode;
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(tick);
        super.onDestroy();
    }
}
