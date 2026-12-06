package com.sportmap.app.map;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.sportmap.app.R;
import com.sportmap.app.checkin.CheckInActivity;
import com.sportmap.app.common.ui.BaseActivity;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 2 地點詳情（工作包 C）。地點名稱、縣市、運動由地圖傳入，其餘目前是示範資料。
 * Screen 2: place detail (work package C). Name, county and sport come from the map; the rest is demo data.
 */
public class PlaceDetailActivity extends BaseActivity {

    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_COUNTY = "county";
    public static final String EXTRA_SPORT = "sport";
    public static final String EXTRA_LIT = "lit";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        Intent intent = getIntent();
        String name = valueOr(intent.getStringExtra(EXTRA_NAME), "合歡山主峰");
        String county = valueOr(intent.getStringExtra(EXTRA_COUNTY), "南投縣");
        String sport = valueOr(intent.getStringExtra(EXTRA_SPORT), "HIKE");
        boolean lit = intent.getBooleanExtra(EXTRA_LIT, true);

        ((TextView) findViewById(R.id.text_name)).setText(name);
        ((TextView) findViewById(R.id.text_subtitle)).setText(county + " · " + Sports.label(sport));
        TextView litTag = findViewById(R.id.text_lit_tag);
        if (lit) {
            // 與原型相同：深綠底、白字、打勾 / Same as the prototype: dark green, white text, check mark
            litTag.setText("已點亮");
            litTag.setBackgroundResource(R.drawable.bg_tag_verified);
            Ui.tintBackground(litTag, R.color.forest_dark);
            litTag.setTextColor(Ui.color(this, R.color.text_on_dark));
            litTag.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check_small, 0, 0, 0);
            litTag.setCompoundDrawablePadding(Ui.dp(this, 6));
        } else {
            litTag.setText("尚未造訪");
            litTag.setBackgroundResource(R.drawable.bg_tag_sand);
            litTag.setTextColor(Ui.color(this, R.color.text_primary));
        }

        // 示範資料 / Demo data
        addStat("海拔", "3,417 m");
        addStat("步道", "2.2 km");
        addStat("難度", "入門");
        addStat("今日天氣", "4°C 晴");

        if (lit) {
            ((TextView) findViewById(R.id.text_visits_title)).setText("造訪紀錄 · 3 次");
            addVisit("2026/01/18", "雪季登頂，拍了 12 張照片", true, "GPS 已驗證");
            addVisit("2025/10/05", "和登山社一起，日出", true, "GPS 已驗證");
            addVisit("2024/07/12", "用舊照片補登", false, "補登");
        } else {
            ((TextView) findViewById(R.id.text_visits_title)).setText("造訪紀錄 · 0 次");
            addVisit("還沒來過", "打卡後就會點亮這個地點", true, "未點亮");
        }

        addBadge("百岳初登", "稀有 · 已獲得", R.drawable.ic_mountain, R.color.rarity_rare, R.color.rarity_rare_bg);
        addBadge("雪季限定", "史詩 · 12–2 月", R.drawable.ic_snow, R.color.rarity_epic, R.color.rarity_epic_bg);

        findViewById(R.id.btn_check_in).setOnClickListener(v ->
                startActivity(new Intent(this, CheckInActivity.class).putExtra(CheckInActivity.EXTRA_PLACE_NAME, name)));
        findViewById(R.id.btn_plan_trip).setOnClickListener(v ->
                Toast.makeText(this, "規劃行程在第六批製作", Toast.LENGTH_SHORT).show());
    }

    private static String valueOr(String value, String fallback) {
        return value != null ? value : fallback;
    }

    private void addStat(String label, String value) {
        LinearLayout row = findViewById(R.id.row_stats);
        View box = LayoutInflater.from(this).inflate(R.layout.item_stat_box, row, false);
        ((TextView) box.findViewById(R.id.text_label)).setText(label);
        ((TextView) box.findViewById(R.id.text_value)).setText(value);
        spaced(row, box);
    }

    private void addVisit(String date, String note, boolean verified, String tag) {
        LinearLayout list = findViewById(R.id.list_visits);
        View item = LayoutInflater.from(this).inflate(R.layout.item_visit, list, false);
        ((TextView) item.findViewById(R.id.text_date)).setText(date);
        ((TextView) item.findViewById(R.id.text_note)).setText(note);
        Ui.verifyTag(item.findViewById(R.id.text_tag), verified, tag);
        Ui.tintBackground(item.findViewById(R.id.dot), verified ? R.color.forest : R.color.status_backfill_dot);
        list.addView(item);
    }

    private void addBadge(String name, String rarity, int icon, int ink, int tint) {
        LinearLayout row = findViewById(R.id.row_badges);
        View card = LayoutInflater.from(this).inflate(R.layout.item_badge_card, row, false);
        ImageView image = card.findViewById(R.id.image_icon);
        image.setImageResource(icon);
        Ui.tint(image, ink);
        Ui.tintBackground(image, tint);
        ((TextView) card.findViewById(R.id.text_name)).setText(name);
        TextView rarityText = card.findViewById(R.id.text_rarity);
        rarityText.setText(rarity);
        rarityText.setTextColor(Ui.color(this, ink));
        spaced(row, card);
    }

    // 同一列的格子之間留 8dp / 8dp gap between items in a row
    private void spaced(LinearLayout row, View child) {
        if (row.getChildCount() > 0) {
            ((ViewGroup.MarginLayoutParams) child.getLayoutParams()).setMarginStart(Ui.dp(this, 8));
        }
        row.addView(child);
    }
}
