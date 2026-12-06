package com.sportmap.app.integration;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Rows;
import com.sportmap.app.common.ui.SimplePageActivity;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 18 Strava／Garmin 串接（工作包 K）：連結帳號、自動同步、確認匯入軌跡經過的地點後點亮。
 * 匯入的軌跡有時間與 GPS，算已驗證打卡。目前是示範資料。
 *
 * Screen 18: Strava / Garmin integration (work package K): link accounts, auto sync, and confirm the
 * places an imported track passed before lighting them. Imported tracks count as verified. Demo data for now.
 */
public class IntegrationsActivity extends SimplePageActivity {

    private final boolean[] linked = {true, false};
    private final boolean[] picked = {false, true, true};
    private boolean done = false;
    private LinearLayout services;
    private LinearLayout pending;

    // 待確認地點：名稱、停留說明 / Places to confirm: name and stay
    private static final String[][] PLACES = {{"大稻埕碼頭", "路過 · 停留 0 分鐘"}, {"關渡自然公園", "停留 25 分鐘"}, {"淡水漁人碼頭", "終點 · 停留 40 分鐘"}};

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPageTitle("Strava／Garmin 串接");
        TextView intro = text("連結運動手錶或 App 後，新的運動紀錄會自動匯入，軌跡經過的地點由你確認後點亮。匯入的軌跡有時間與 GPS，算已驗證打卡。",
                13, false, R.color.text_secondary);
        intro.setLineSpacing(Ui.dp(this, 3), 1f);
        content.addView(intro, matchWrap(4));
        services = new LinearLayout(this);
        services.setOrientation(LinearLayout.VERTICAL);
        content.addView(services);
        addSection(content, "待確認的地點");
        pending = new LinearLayout(this);
        pending.setOrientation(LinearLayout.VERTICAL);
        content.addView(pending, matchWrap(8));
        renderServices();
        renderPending();
    }

    private void renderServices() {
        services.removeAllViews();
        services.addView(service(0, "Strava", "S"));
        services.addView(service(1, "Garmin Connect", "G"));
    }

    // 服務卡：連結／解除連結；連結後才有自動同步開關 / Service card: link or unlink; auto sync only when linked
    private View service(int i, String name, String letter) {
        LinearLayout card = Rows.card(this);
        card.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 4));
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 0, 0, Ui.dp(this, 10));
        TextView logo = text(letter, 16, true, R.color.text_primary);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(Ui.rounded(Ui.color(this, R.color.sand), Ui.dp(this, 12)));
        row.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(this, 12), 0, 0, 0);
        texts.addView(text(name, 16, true, R.color.text_primary));
        texts.addView(text(linked[i] ? "已連結 · 上次同步 10 分鐘前" : "尚未連結", 12, false,
                linked[i] ? R.color.status_verified_text : R.color.text_secondary));
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        MaterialButton action = new MaterialButton(this, null, linked[i]
                ? com.google.android.material.R.attr.materialButtonOutlinedStyle : com.google.android.material.R.attr.materialButtonStyle);
        action.setText(linked[i] ? "解除連結" : "連結帳號");
        action.setCornerRadius(Ui.dp(this, 19));
        if (linked[i]) {
            action.setTextColor(Ui.color(this, R.color.status_backfill_text));
            action.setStrokeColorResource(R.color.border);
        } else {
            action.setBackgroundTintList(ColorStateList.valueOf(Ui.color(this, R.color.forest_dark)));
            action.setTextColor(Ui.color(this, R.color.text_on_dark));
        }
        action.setId(i == 0 ? R.id.btn_link_strava : R.id.btn_link_garmin);
        action.setOnClickListener(v -> {
            linked[i] = !linked[i];
            renderServices();
        });
        row.addView(action, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 44)));
        card.addView(row);
        if (linked[i]) {
            LinearLayout sw = new LinearLayout(this);
            sw.setOrientation(LinearLayout.VERTICAL);
            Rows.addDivider(sw);
            Rows.addSwitch(sw, "自動同步新活動", null, true, on -> { });
            card.addView(sw);
        }
        return card;
    }

    private void renderPending() {
        pending.removeAllViews();
        if (done) {
            int count = countPicked();
            LinearLayout banner = new LinearLayout(this);
            banner.setGravity(Gravity.CENTER_VERTICAL);
            banner.setBackgroundResource(R.drawable.bg_note_verified);
            int p = Ui.dp(this, 16);
            banner.setPadding(p, p, p, p);
            ImageView check = new ImageView(this);
            check.setImageResource(R.drawable.ic_check);
            Ui.tint(check, R.color.forest_dark);
            banner.addView(check, new LinearLayout.LayoutParams(Ui.dp(this, 28), Ui.dp(this, 28)));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(Ui.dp(this, 12), 0, 0, 0);
            TextView title = text("已點亮 " + count + " 個地點", 15, true, R.color.status_verified_text);
            title.setId(R.id.text_lit_result);
            texts.addView(title);
            texts.addView(text("已加入足跡與日誌", 12, false, R.color.status_verified_text));
            banner.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            MaterialButton again = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            again.setText("重新示範");
            again.setTextColor(Ui.color(this, R.color.forest_dark));
            again.setStrokeColorResource(R.color.forest_dark);
            again.setCornerRadius(Ui.dp(this, 18));
            again.setOnClickListener(v -> {
                done = false;
                renderPending();
            });
            banner.addView(again, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 40)));
            pending.addView(banner);
            return;
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        // 活動標題 / Activity header
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        int p = Ui.dp(this, 14);
        head.setPadding(p, Ui.dp(this, 12), p, Ui.dp(this, 12));
        ImageView route = new ImageView(this);
        route.setImageResource(R.drawable.ic_route);
        route.setBackground(Ui.rounded(0xFFEAF0E2, Ui.dp(this, 8)));
        Ui.tint(route, R.color.sport_bike);
        int rp = Ui.dp(this, 8);
        route.setPadding(rp, rp, rp, rp);
        head.addView(route, new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 40)));
        LinearLayout ht = new LinearLayout(this);
        ht.setOrientation(LinearLayout.VERTICAL);
        ht.setPadding(Ui.dp(this, 12), 0, 0, 0);
        ht.addView(text("週六晨騎", 15, true, R.color.text_primary));
        ht.addView(text("Strava · 11/30 06:12 · 自行車 42.3 km · 2 時 05 分", 12, false, R.color.text_secondary));
        head.addView(ht);
        card.addView(head);

        for (int i = 0; i < PLACES.length; i++) {
            final int index = i;
            View divider = new View(this);
            divider.setBackgroundColor(Ui.color(this, R.color.divider));
            card.addView(divider, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 1)));
            MaterialCheckBox box = new MaterialCheckBox(this);
            box.setText(PLACES[i][0] + "\n" + PLACES[i][1]);
            box.setTextSize(14);
            box.setTextColor(Ui.color(this, R.color.text_primary));
            box.setButtonTintList(getColorStateList(R.color.checkbox_tint));
            box.setChecked(picked[i]);
            box.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), 0, Ui.dp(this, 8));
            box.setOnCheckedChangeListener((b, checked) -> {
                picked[index] = checked;
                updateConfirm();
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            blp.setMargins(Ui.dp(this, 8), 0, Ui.dp(this, 8), 0);
            card.addView(box, blp);
        }
        TextView note = text("停留超過 5 分鐘的地點會先幫你勾選；只是路過的地點預設不勾。", 12, false, R.color.text_secondary);
        note.setBackgroundColor(0xFFF8F5EE);
        note.setPadding(p, Ui.dp(this, 10), p, Ui.dp(this, 10));
        card.addView(note);
        MaterialButton confirm = (MaterialButton) getLayoutInflater().inflate(R.layout.item_primary_button, card, false);
        confirm.setId(R.id.btn_confirm_places);
        confirm.setOnClickListener(v -> {
            done = true;
            renderPending();
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 48));
        clp.setMargins(p, Ui.dp(this, 12), p, Ui.dp(this, 14));
        card.addView(confirm, clp);
        pending.addView(card);
        updateConfirm();
    }

    private int countPicked() {
        int n = 0;
        for (boolean b : picked) {
            if (b) {
                n++;
            }
        }
        return n;
    }

    private void updateConfirm() {
        MaterialButton confirm = findViewById(R.id.btn_confirm_places);
        if (confirm != null) {
            int n = countPicked();
            confirm.setText("點亮 " + n + " 個地點");
            confirm.setEnabled(n > 0);
        }
    }
}
