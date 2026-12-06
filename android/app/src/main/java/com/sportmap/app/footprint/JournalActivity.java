package com.sportmap.app.footprint;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.BaseActivity;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.map.PlaceDetailActivity;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 畫面 6 日誌詳情／寫日誌（工作包 E）。右上角按鈕切換「檢視」與「編輯」，目前是示範資料。
 * Screen 6: journal detail and editor (work package E). The top-right button switches between
 * viewing and editing. Demo data for now.
 */
public class JournalActivity extends BaseActivity {

    public static final String EXTRA_PLACE = "place";

    // 照片示意圖 / Placeholder photos
    private static final int[] PHOTOS = {R.drawable.photo_snow, R.drawable.photo_forest, R.drawable.photo_sunset,
            R.drawable.photo_peak, R.drawable.photo_deep, R.drawable.photo_clay};

    // 標籤群組與選項 / Tag groups and their options
    private final Map<String, String[]> tagOptions = new LinkedHashMap<>();
    // 目前選的標籤 / Currently chosen tags
    private final Map<String, String> tags = new LinkedHashMap<>();

    private boolean editing = false;
    private String title = "合歡山主峰 雪季登頂";
    private String note = "清晨五點從松雪樓出發，步道上的積雪大概到腳踝。登頂時剛好雲海散開，可以看到奇萊北峰。這是第三次來，但第一次遇到下雪！";
    private String place;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal);

        place = getIntent().getStringExtra(EXTRA_PLACE);
        if (place == null) {
            place = "合歡山主峰";
        }
        tagOptions.put("天氣", new String[]{"晴", "多雲", "雨", "雪"});
        tagOptions.put("心情", new String[]{"超開心", "還不錯", "好累"});
        tagOptions.put("難度感受", new String[]{"輕鬆", "剛好", "吃力"});
        tags.put("天氣", "晴");
        tags.put("心情", "超開心");
        tags.put("難度感受", "輕鬆");

        buildAlbum();
        buildTrackStats();
        buildRecord();
        buildEditPhotos();
        buildTagPickers();

        findViewById(R.id.btn_edit).setOnClickListener(v -> toggleEdit());
        findViewById(R.id.btn_view_place).setOnClickListener(v -> startActivity(
                new Intent(this, PlaceDetailActivity.class).putExtra(PlaceDetailActivity.EXTRA_NAME, place)));
        findViewById(R.id.btn_share).setOnClickListener(v ->
                Toast.makeText(this, "分享功能開發中", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btn_add_photo).setOnClickListener(v ->
                Toast.makeText(this, "選擇照片功能開發中", Toast.LENGTH_SHORT).show());
        render();
    }

    // 檢視 ↔ 編輯；按「儲存」時把輸入內容存回來 / View ↔ edit; "Save" keeps what was typed
    private void toggleEdit() {
        if (editing) {
            title = text(R.id.edit_title, title);
            note = text(R.id.edit_note, note);
        } else {
            ((TextInputEditText) findViewById(R.id.edit_title)).setText(title);
            ((TextInputEditText) findViewById(R.id.edit_note)).setText(note);
        }
        editing = !editing;
        TransitionManager.beginDelayedTransition(findViewById(R.id.journal_root), new Fade().setDuration(180));
        render();
    }

    private String text(int id, String fallback) {
        CharSequence s = ((TextInputEditText) findViewById(id)).getText();
        return s == null || s.toString().trim().isEmpty() ? fallback : s.toString().trim();
    }

    private void render() {
        findViewById(R.id.group_view).setVisibility(editing ? View.GONE : View.VISIBLE);
        findViewById(R.id.group_edit).setVisibility(editing ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.text_header)).setText(editing ? "編輯日誌" : "日誌");

        // 編輯鈕：檢視時沙色、編輯時深綠「儲存」/ Edit button: sand when viewing, dark green "Save" when editing
        MaterialButton edit = findViewById(R.id.btn_edit);
        edit.setText(editing ? "儲存" : "編輯");
        edit.setBackgroundTintList(ColorStateList.valueOf(Ui.color(this, editing ? R.color.forest_dark : R.color.sand)));
        edit.setTextColor(Ui.color(this, editing ? R.color.text_on_dark : R.color.text_primary));

        ((TextView) findViewById(R.id.text_meta)).setText("2026/01/18 週日 · 南投縣 · 登山");
        ((TextView) findViewById(R.id.text_title)).setText(title);
        ((TextView) findViewById(R.id.text_note)).setText(note);

        ChipGroup viewTags = findViewById(R.id.group_view_tags);
        viewTags.removeAllViews();
        addViewTag(viewTags, "天氣 " + tags.get("天氣") + " · -2°C");
        addViewTag(viewTags, "心情 " + tags.get("心情"));
        addViewTag(viewTags, "難度 " + tags.get("難度感受"));
    }

    private void addViewTag(ChipGroup group, String text) {
        TextView tag = new TextView(this);
        tag.setText(text);
        tag.setTextSize(12);
        tag.setTextColor(Ui.color(this, R.color.text_primary));
        tag.setBackgroundResource(R.drawable.bg_tag_sand);
        int h = Ui.dp(this, 10);
        tag.setPadding(h, Ui.dp(this, 4), h, Ui.dp(this, 4));
        group.addView(tag);
    }

    // 相簿：第一張大圖佔兩列高 / Album: the first photo is two rows tall
    private void buildAlbum() {
        LinearLayout top = findViewById(R.id.row_photos_top);
        LinearLayout bottom = findViewById(R.id.row_photos_bottom);
        int gap = Ui.dp(this, 6);
        int small = (getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 40) - gap * 2) / 3;

        top.addView(photo(PHOTOS[0]), new LinearLayout.LayoutParams(small * 2 + gap, small * 2 + gap));
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(small, ViewGroup.LayoutParams.WRAP_CONTENT);
        colLp.setMarginStart(gap);
        column.addView(photo(PHOTOS[1]), new LinearLayout.LayoutParams(small, small));
        LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(small, small);
        second.topMargin = gap;
        column.addView(photo(PHOTOS[2]), second);
        top.addView(column, colLp);

        for (int i = 3; i < 6; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(small, small);
            if (i > 3) {
                lp.setMarginStart(gap);
            }
            bottom.addView(photo(PHOTOS[i]), lp);
        }
    }

    private ImageView photo(int drawable) {
        ImageView image = new ImageView(this);
        image.setImageResource(drawable);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundResource(R.drawable.bg_photo);
        image.setClipToOutline(true);   // 照片圓角 / Rounded photo corners
        image.setContentDescription("日誌照片");
        return image;
    }

    private void buildTrackStats() {
        LinearLayout row = findViewById(R.id.row_track_stats);
        String[][] stats = {{"距離", "2.2 km"}, {"時間", "1:48"}, {"爬升", "+312 m"}, {"最高", "3,417 m"}};
        for (String[] s : stats) {
            View box = LayoutInflater.from(this).inflate(R.layout.item_stat_box, row, false);
            box.setBackground(null);
            ((TextView) box.findViewById(R.id.text_label)).setText(s[0]);
            TextView value = box.findViewById(R.id.text_value);
            value.setText(s[1]);
            value.setTextSize(15);
            row.addView(box);
        }
    }

    private void buildRecord() {
        LinearLayout list = findViewById(R.id.list_record);
        String[][] rows = {{"驗證方式", "GPS 已驗證"}, {"抵達時間", "06:42"}, {"與地點距離", "38 m"}, {"這次獲得", "雪季限定徽章（史詩）"}};
        for (String[] r : rows) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_record_row, list, false);
            ((TextView) row.findViewById(R.id.text_label)).setText(r[0]);
            TextView value = row.findViewById(R.id.text_value);
            value.setText(r[1]);
            if ("驗證方式".equals(r[0])) {
                value.setTextColor(Ui.color(this, R.color.status_verified_text));
                value.setTypeface(null, android.graphics.Typeface.BOLD);
            }
            list.addView(row);
        }
    }

    private void buildEditPhotos() {
        LinearLayout row = findViewById(R.id.row_edit_photos);
        int size = Ui.dp(this, 76);
        for (int i = 0; i < 4; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMarginStart(Ui.dp(this, 8));
            row.addView(photo(PHOTOS[i]), lp);
        }
    }

    // 編輯模式的標籤選擇（每組單選）/ Tag pickers in edit mode (one choice per group)
    private void buildTagPickers() {
        LinearLayout container = findViewById(R.id.group_tag_pickers);
        for (Map.Entry<String, String[]> group : tagOptions.entrySet()) {
            TextView label = new TextView(this);
            label.setText(group.getKey());
            label.setTextAppearance(R.style.TextAppearance_SportMap_Section);
            label.setTextSize(14);
            label.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 6));
            container.addView(label);

            ChipGroup chips = new ChipGroup(this);
            chips.setSingleSelection(true);
            chips.setSelectionRequired(true);
            chips.setChipSpacingHorizontal(Ui.dp(this, 6));
            for (String option : group.getValue()) {
                Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip, chips, false);
                chip.setText(option);
                chip.setChecked(option.equals(tags.get(group.getKey())));
                chip.setOnCheckedChangeListener((b, checked) -> {
                    if (checked) {
                        tags.put(group.getKey(), option);
                    }
                });
                chips.addView(chip);
            }
            container.addView(chips);
        }
    }
}
