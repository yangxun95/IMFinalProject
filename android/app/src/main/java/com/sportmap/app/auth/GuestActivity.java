package com.sportmap.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.model.Place;
import com.sportmap.app.common.ui.BaseActivity;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.map.TaiwanMapView;

import java.util.ArrayList;
import java.util.List;

/**
 * 畫面 25 訪客模式（工作包 A）：不註冊也能看地圖（地點都是灰的），按「打卡」會從下方跳出邀請註冊的卡片。
 * Screen 25: guest mode (work package A): the map is browsable without an account (all places grey);
 * "Check in" slides up a sheet inviting the visitor to sign up.
 */
public class GuestActivity extends BaseActivity {

    private static final String[] PERKS = {"GPS 打卡點亮地圖，解鎖「初次點亮」徽章", "日誌、照片自動存到雲端", "加入好友排行榜和揪團"};

    private View scrim;
    private View sheet;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guest);
        scrim = findViewById(R.id.scrim);
        sheet = findViewById(R.id.sheet);

        TaiwanMapView map = findViewById(R.id.guest_map);
        List<Place> places = DemoData.places();
        List<Boolean> lit = new ArrayList<>();
        for (int i = 0; i < places.size(); i++) {
            lit.add(false);   // 訪客還沒有任何紀錄 / A guest has no records yet
        }
        map.setPlaces(places, lit);
        map.setOnPinClickListener(p -> openSheet());

        LinearLayout perks = findViewById(R.id.list_perks);
        for (String perk : PERKS) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            ImageView check = new ImageView(this);
            check.setImageResource(R.drawable.ic_check);
            check.setBackgroundResource(R.drawable.bg_circle);
            Ui.tint(check, R.color.forest_dark);
            int p = Ui.dp(this, 5);
            check.setPadding(p, p, p, p);
            row.addView(check, new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24)));
            TextView t = new TextView(this);
            t.setText(perk);
            t.setTextSize(14);
            t.setTextColor(Ui.color(this, R.color.text_primary));
            t.setPadding(Ui.dp(this, 10), 0, 0, 0);
            row.addView(t);
            perks.addView(row);
        }

        findViewById(R.id.btn_guest_check_in).setOnClickListener(v -> openSheet());
        scrim.setOnClickListener(v -> closeSheet());
        findViewById(R.id.btn_sheet_close).setOnClickListener(v -> closeSheet());
        findViewById(R.id.btn_sheet_register).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        View.OnClickListener login = v -> startActivity(new Intent(this, LoginActivity.class));
        findViewById(R.id.btn_sheet_login).setOnClickListener(login);
        findViewById(R.id.btn_guest_login).setOnClickListener(login);
        // 與原型相同：一進來就先顯示邀請卡 / Same as the prototype: the sheet is open at first
    }

    // 底部卡從下方滑入、遮罩淡入 / The sheet slides up and the scrim fades in
    private void openSheet() {
        scrim.setVisibility(View.VISIBLE);
        sheet.setVisibility(View.VISIBLE);
        scrim.setAlpha(0f);
        scrim.animate().alpha(1f).setDuration(200).start();
        sheet.setTranslationY(Ui.dp(this, 120));
        sheet.animate().translationY(0f).setDuration(220).start();
    }

    private void closeSheet() {
        scrim.animate().alpha(0f).setDuration(180).withEndAction(() -> scrim.setVisibility(View.GONE)).start();
        sheet.animate().translationY(sheet.getHeight()).setDuration(200).withEndAction(() -> sheet.setVisibility(View.GONE)).start();
    }

    /** 測試用 / For tests */
    public boolean isSheetOpen() {
        return sheet.getVisibility() == View.VISIBLE;
    }
}
