package com.sportmap.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.sportmap.app.MainActivity;
import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.ui.SimplePageActivity;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 23 登入／忘記密碼（工作包 A）。
 * 示範帳號 trail@example.com／hiking2026；密碼錯誤會顯示剩幾次，錯 5 次暫時鎖定 15 分鐘。
 * 目前帳號是寫死的，之後由工作包 A 改成呼叫後端登入 API。
 *
 * Screen 23: login and password reset (work package A).
 * Demo account trail@example.com / hiking2026; wrong passwords show the attempts left and lock after five.
 * The account is hard-coded for now; package A replaces this with the backend login API.
 */
public class LoginActivity extends SimplePageActivity {

    static final String DEMO_EMAIL = "trail@example.com";
    static final String DEMO_PASSWORD = "hiking2026";
    private static final int MAX_FAILS = 5;

    private int fails = 0;
    private TextInputLayout email;
    private TextInputLayout password;
    private TextView error;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showLogin();
    }

    private void fade() {
        TransitionManager.beginDelayedTransition(findViewById(R.id.page_root), new Fade().setDuration(180));
    }

    // ===== 登入 / Log in =====
    private void showLogin() {
        setPageTitle("登入");
        content.removeAllViews();
        bottom.removeAllViews();
        content.addView(text("歡迎回來", 24, true, R.color.text_primary), matchWrap(4));
        content.addView(text("登入後繼續點亮你的地圖。", 14, false, R.color.text_secondary), matchWrap(4));

        email = Fields.outlined(this, "Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, false);
        email.setId(R.id.field_email);
        content.addView(email, matchWrap(16));
        password = Fields.outlined(this, "密碼", 0, true);
        password.setId(R.id.field_password);
        content.addView(password, matchWrap(12));

        TextView forgot = text("忘記密碼？", 13, true, R.color.forest);
        forgot.setId(R.id.btn_forgot);
        forgot.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        forgot.setMinHeight(Ui.dp(this, 44));
        forgot.setOnClickListener(v -> showForgot());
        content.addView(forgot, matchWrap(0));

        error = text("", 13, false, R.color.status_backfill_text);
        error.setId(R.id.text_login_error);
        error.setBackgroundResource(R.drawable.bg_note_backfill);
        int p = Ui.dp(this, 12);
        error.setPadding(p, Ui.dp(this, 10), p, Ui.dp(this, 10));
        error.setVisibility(View.GONE);
        error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
        content.addView(error, matchWrap(4));
        Fields.onChange(email, () -> error.setVisibility(View.GONE));
        Fields.onChange(password, () -> error.setVisibility(View.GONE));

        TextView toRegister = text("還沒有帳號？建立帳號", 14, true, R.color.forest);
        toRegister.setGravity(Gravity.CENTER);
        toRegister.setMinHeight(Ui.dp(this, 44));
        toRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
        content.addView(toRegister, matchWrap(12));

        // 示範帳號說明 / Demo account box
        LinearLayout demo = new LinearLayout(this);
        demo.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable box = new android.graphics.drawable.GradientDrawable();
        box.setCornerRadius(Ui.dp(this, 12));
        box.setStroke(Ui.dp(this, 1), Ui.color(this, R.color.moss), Ui.dp(this, 5), Ui.dp(this, 4));
        demo.setBackground(box);
        demo.setPadding(p, p, p, p);
        TextView info = text("示範帳號：" + DEMO_EMAIL + "／" + DEMO_PASSWORD + "\n輸入錯的密碼可以看到錯誤提示。", 12, false, R.color.text_secondary);
        info.setLineSpacing(Ui.dp(this, 3), 1f);
        demo.addView(info);
        MaterialButton fill = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        fill.setId(R.id.btn_fill_demo);
        fill.setText("填入示範帳號");
        fill.setTextColor(Ui.color(this, R.color.forest));
        fill.setStrokeColorResource(R.color.moss);
        fill.setCornerRadius(Ui.dp(this, 17));
        fill.setOnClickListener(v -> {
            if (email.getEditText() != null && password.getEditText() != null) {
                email.getEditText().setText(DEMO_EMAIL);
                password.getEditText().setText(DEMO_PASSWORD);
            }
        });
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 40));
        flp.topMargin = Ui.dp(this, 6);
        demo.addView(fill, flp);
        content.addView(demo, matchWrap(8));

        MaterialButton login = addBottomPrimary("登入", 1f);
        login.setId(R.id.btn_submit);
        login.setOnClickListener(v -> submit());
    }

    private void submit() {
        String e = Fields.text(email).trim();
        String p = Fields.text(password);
        if (fails >= MAX_FAILS) {
            showError("密碼錯誤 5 次，帳號已暫時鎖定 15 分鐘，以保護你的帳號安全。");
        } else if (e.isEmpty() || p.isEmpty()) {
            showError("請輸入 Email 和密碼。");
        } else if (DEMO_EMAIL.equals(e) && DEMO_PASSWORD.equals(p)) {
            fails = 0;
            showWelcomeBack();
        } else {
            fails++;
            showError(fails >= MAX_FAILS
                    ? "密碼錯誤 5 次，帳號已暫時鎖定 15 分鐘，以保護你的帳號安全。"
                    : "Email 或密碼不正確（還可以再試 " + (MAX_FAILS - fails) + " 次）。");
        }
    }

    private void showError(String message) {
        error.setText(message);
        error.setVisibility(View.VISIBLE);
    }

    // ===== 登入成功 / Logged in =====
    private void showWelcomeBack() {
        fade();
        content.removeAllViews();
        bottom.removeAllViews();
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(0, Ui.dp(this, 60), 0, 0);
        col.addView(Ui.avatar(this, "山林小徑", DemoData.avatarColor("我"), 84, 0));
        TextView hi = text("嗨，山林小徑", 22, true, R.color.text_primary);
        hi.setId(R.id.text_welcome_back);
        hi.setPadding(0, Ui.dp(this, 14), 0, 0);
        col.addView(hi);
        TextView sub = text("你離開的這段時間，好友點亮了 4 個新地點。", 14, false, R.color.text_secondary);
        sub.setPadding(0, Ui.dp(this, 6), 0, 0);
        col.addView(sub);
        content.addView(col);
        MaterialButton enter = addBottomPrimary("進入地圖", 1f);
        enter.setId(R.id.btn_enter_map);
        enter.setOnClickListener(v -> goToMain(this));
    }

    // ===== 忘記密碼 / Forgot password =====
    private void showForgot() {
        fade();
        setPageTitle("忘記密碼");
        content.removeAllViews();
        bottom.removeAllViews();
        content.addView(text("重設密碼", 24, true, R.color.text_primary), matchWrap(4));
        TextView desc = text("輸入註冊時的 Email，我們會寄一封重設密碼的連結給你，連結 30 分鐘內有效。", 14, false, R.color.text_secondary);
        desc.setLineSpacing(Ui.dp(this, 3), 1f);
        content.addView(desc, matchWrap(6));
        TextInputLayout resetEmail = Fields.outlined(this, "Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, false);
        content.addView(resetEmail, matchWrap(16));
        TextView sent = text("已寄出！如果這個 Email 有註冊過，幾分鐘內會收到信。", 13, false, R.color.status_verified_text);
        sent.setId(R.id.text_reset_sent);
        sent.setBackgroundResource(R.drawable.bg_note_verified);
        int p = Ui.dp(this, 12);
        sent.setPadding(p, p, p, p);
        sent.setVisibility(View.GONE);
        content.addView(sent, matchWrap(12));
        TextView back = text("回到登入", 14, true, R.color.forest);
        back.setGravity(Gravity.CENTER);
        back.setMinHeight(Ui.dp(this, 44));
        back.setOnClickListener(v -> {
            fade();
            showLogin();
        });
        content.addView(back, matchWrap(8));
        MaterialButton send = addBottomPrimary("寄送重設連結", 1f);
        send.setId(R.id.btn_send_reset);
        send.setOnClickListener(v -> {
            sent.setVisibility(View.VISIBLE);
            send.setText("重新寄送");
        });
    }

    /** 進入主畫面並清掉登入流程的畫面 / Open the main screen and clear the sign-in screens */
    static void goToMain(android.app.Activity from) {
        Intent intent = new Intent(from, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
        from.finish();
    }
}
