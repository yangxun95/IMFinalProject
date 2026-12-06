package com.sportmap.app.checkin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.BaseActivity;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 3 打卡流程（工作包 D）：選擇方式 → 驗證 → 完成。
 * 目前驗證結果是示範資料；實作時把 showVerify() 換成真的 GPS／EXIF 檢查，完成時呼叫後端打卡 API。
 *
 * Screen 3: check-in flow (work package D): method → verify → done.
 * Verification results are demo data for now; replace showVerify() with real GPS / EXIF checks
 * and call the backend check-in API when finishing.
 */
public class CheckInActivity extends BaseActivity {

    public static final String EXTRA_PLACE_NAME = "place_name";

    // 三種打卡方式 / The three check-in methods
    private static final String GPS = "gps";
    private static final String PHOTO = "photo";
    private static final String MANUAL = "manual";

    private int step = 0;               // 0 選方式、1 驗證、2 完成 / 0 method, 1 verify, 2 done
    private String method = GPS;
    private String placeName;

    private LinearLayout listMethods;
    private MaterialButton btnNext;
    private MaterialButton btnRestart;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_in);

        placeName = getIntent().getStringExtra(EXTRA_PLACE_NAME);
        if (placeName == null) {
            placeName = "合歡山主峰";
        }
        ((TextView) findViewById(R.id.text_place)).setText(placeName);

        listMethods = findViewById(R.id.list_methods);
        btnNext = findViewById(R.id.btn_next);
        btnRestart = findViewById(R.id.btn_restart);

        btnNext.setOnClickListener(v -> {
            if (step == 2) {
                finish();   // 回到地圖 / Back to the map
            } else {
                step++;
                render();
            }
        });
        btnRestart.setOnClickListener(v -> {
            step = 0;
            method = GPS;
            render();
        });
        render();
    }

    // 依目前步驟更新整個畫面 / Redraw the screen for the current step
    private void render() {
        // 步驟切換時淡入淡出 / Cross-fade between steps
        android.transition.TransitionManager.beginDelayedTransition(findViewById(R.id.check_in_root),
                new android.transition.Fade().setDuration(180));
        renderSteps();
        findViewById(R.id.step_method).setVisibility(step == 0 ? View.VISIBLE : View.GONE);
        findViewById(R.id.step_verify).setVisibility(step == 1 ? View.VISIBLE : View.GONE);
        findViewById(R.id.step_done).setVisibility(step == 2 ? View.VISIBLE : View.GONE);
        btnRestart.setVisibility(step == 2 ? View.VISIBLE : View.GONE);
        btnNext.setText(step == 0 ? "下一步" : step == 1 ? "完成打卡" : "回到地圖");

        if (step == 0) {
            showMethods();
        } else if (step == 1) {
            showVerify();
        } else {
            showDone();
        }
    }

    private void renderSteps() {
        LinearLayout row = findViewById(R.id.row_steps);
        row.removeAllViews();
        String[] labels = {"選擇方式", "驗證", "完成"};
        for (int i = 0; i < labels.length; i++) {
            View item = LayoutInflater.from(this).inflate(R.layout.item_step, row, false);
            Ui.tintBackground(item.findViewById(R.id.bar), i <= step ? R.color.forest : R.color.border);
            TextView label = item.findViewById(R.id.text_label);
            label.setText(labels[i]);
            label.setTextColor(Ui.color(this, i <= step ? R.color.text_primary : R.color.text_secondary));
            if (i == step) {
                label.setTypeface(label.getTypeface(), android.graphics.Typeface.BOLD);
            }
            if (i > 0) {
                ((ViewGroup.MarginLayoutParams) item.getLayoutParams()).setMarginStart(Ui.dp(this, 6));
            }
            row.addView(item);
        }
    }

    // 步驟 1：三張方式卡片，選中的有綠色粗框 / Step 1: three method cards; the chosen one has a green border
    private void showMethods() {
        listMethods.removeAllViews();
        addMethod(GPS, "GPS", "GPS 定位打卡", true, "比對目前位置與地點距離，需在 200 公尺內。");
        addMethod(PHOTO, "照片", "照片定位補登", true, "讀取照片 EXIF 的拍攝位置與時間，適合事後補登。");
        addMethod(MANUAL, "手動", "手動打卡", false, "沒有定位資料時使用，不列入排行榜與稀有徽章。");
    }

    private void addMethod(String id, String shortLabel, String title, boolean verified, String desc) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_method, listMethods, false);
        TextView shortText = card.findViewById(R.id.text_short);
        shortText.setText(shortLabel);
        shortText.setBackgroundResource(verified ? R.drawable.bg_tag_verified : R.drawable.bg_tag_backfill);
        shortText.setTextColor(Ui.color(this, verified ? R.color.status_verified_text : R.color.status_backfill_text));
        ((TextView) card.findViewById(R.id.text_title)).setText(title);
        Ui.verifyTag(card.findViewById(R.id.text_tag), verified, verified ? "列入排行榜" : "標記補登");
        ((TextView) card.findViewById(R.id.text_desc)).setText(desc);
        card.setBackgroundResource(id.equals(method) ? R.drawable.bg_card_selected : R.drawable.bg_card);
        card.setOnClickListener(v -> {
            method = id;
            showMethods();
        });
        listMethods.addView(card);
    }

    // 步驟 2：驗證結果（示範資料）/ Step 2: verification results (demo data)
    private void showVerify() {
        boolean verified = !MANUAL.equals(method);
        TextView title = findViewById(R.id.text_verify_title);
        findViewById(R.id.image_photo).setVisibility(PHOTO.equals(method) ? View.VISIBLE : View.GONE);
        findViewById(R.id.group_manual).setVisibility(MANUAL.equals(method) ? View.VISIBLE : View.GONE);

        LinearLayout checks = findViewById(R.id.list_checks);
        checks.removeAllViews();
        if (GPS.equals(method)) {
            title.setText("正在驗證你的位置");
            addCheck(checks, "定位權限", "已開啟", true);
            addCheck(checks, "與地點距離", "38 m", true);
            addCheck(checks, "定位精準度", "± 8 m", true);
            addCheck(checks, "移動速度", "正常", true);
        } else if (PHOTO.equals(method)) {
            title.setText("分析照片資訊");
            addCheck(checks, "EXIF 拍攝位置", "24.142, 121.271", true);
            addCheck(checks, "與地點距離", "45 m", true);
            addCheck(checks, "拍攝時間", "2026/01/18 06:42", true);
            addCheck(checks, "照片未經編輯", "通過", true);
        } else {
            title.setText("手動補登");
            addCheck(checks, "定位資料", "無", false);
            addCheck(checks, "照片資料", "無", false);
        }

        TextView note = findViewById(R.id.text_verify_note);
        note.setText(verified ? "防作弊檢查全部通過，這次打卡會列入排行榜。"
                : "這次打卡會標示「補登」，地點仍會點亮，但不列入排行榜與稀有徽章。");
        note.setBackgroundResource(verified ? R.drawable.bg_note_verified : R.drawable.bg_note_backfill);
        note.setTextColor(Ui.color(this, verified ? R.color.status_verified_text : R.color.status_backfill_text));
    }

    private void addCheck(LinearLayout list, String label, String value, boolean ok) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_check_row, list, false);
        ImageView icon = row.findViewById(R.id.image_icon);
        icon.setImageResource(ok ? R.drawable.ic_check : R.drawable.ic_warn);
        Ui.tint(icon, R.color.text_on_dark);
        Ui.tintBackground(icon, ok ? R.color.forest : R.color.status_backfill_dot);
        ((TextView) row.findViewById(R.id.text_label)).setText(label);
        ((TextView) row.findViewById(R.id.text_value)).setText(value);
        list.addView(row);
    }

    // 步驟 3：完成畫面 / Step 3: done
    private void showDone() {
        boolean verified = !MANUAL.equals(method);
        ImageView pin = findViewById(R.id.image_done_pin);
        Ui.tint(pin, verified ? R.color.forest : R.color.status_backfill_dot);
        Ui.tintBackground(pin, verified ? R.color.sage : R.color.status_backfill_bg);
        ((TextView) findViewById(R.id.text_done_place)).setText(placeName + " · 第 4 次造訪");
        Ui.verifyTag(findViewById(R.id.text_done_tag), verified, verified ? "已驗證 · 列入排行榜" : "補登 · 不列入排行榜");

        ImageView badge = findViewById(R.id.image_badge);
        Ui.tint(badge, R.color.rarity_epic);
        Ui.tintBackground(badge, R.color.rarity_epic_bg);
        ((TextView) findViewById(R.id.text_badge_head)).setText(
                verified ? "獲得新徽章" : "補登不會獲得稀有徽章，這枚徽章仍未解鎖");
    }
}
