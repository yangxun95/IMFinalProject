package com.sportmap.app.trip;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.network.ApiClient;
import com.sportmap.app.common.ui.SimplePageActivity;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.social.GroupCreateActivity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 畫面 27 規劃行程（工作包 I）：路線、時間（自動算預計下山時間）、天氣、裝備清單、同行人、緊急聯絡人。
 * 預估時間公式：平地每小時 2 km，每爬升 300 m 多加 30 分鐘（後端 TripTimes 用同一個公式）。
 * 「儲存行程」會 POST /api/trips 存進資料庫。路線目前固定是合歡山主峰的示範路線；
 * 天氣是示範資料，之後接中央氣象署開放資料。
 *
 * Screen 27: trip planning (work package I): route, time (return time calculated automatically), weather,
 * gear checklist, companions and an emergency contact. Estimate: 2 km per hour on the flat plus 30 minutes
 * per 300 m of climb (the backend TripTimes uses the same formula). "Save" POSTs to /api/trips. The route is
 * still the fixed Hehuan demo route; weather is demo data until the Central Weather Administration open data
 * is connected.
 */
public class TripPlanActivity extends SimplePageActivity {

    // 路線：合歡山主峰（places.id = 1），距離 4.4 km、爬升 312 m / Route: Hehuan main peak (id 1), 4.4 km, 312 m climb
    private static final long PLACE_ID = 1;
    private static final String PLACE_NAME = "合歡山主峰";
    private static final double DISTANCE_KM = 4.4;
    private static final int CLIMB_M = 312;
    private static final int START_MINUTES = 5 * 60;   // 05:00 出發 / 05:00 start

    // 裝備：名稱、是否因天氣建議 / Gear: name, suggested because of the weather
    private static final String[][] GEAR = {{"頭燈＋備用電池", "0"}, {"保暖層（羽絨衣）", "1"}, {"手套、毛帽", "1"}, {"冰爪", "1"},
            {"雨衣", "0"}, {"水 1.5 L", "0"}, {"行動糧", "0"}, {"行動電源", "0"}};
    private final boolean[] packed = {true, true, true, false, false, true, true, false};
    private final String[] friends = {"小美", "大熊", "阿哲", "小安"};
    private final boolean[] going = {true, true, false, false};

    private int rest = 30;
    private TextInputEditText dateField;
    private TextInputEditText timeField;
    private TextView returnTime;
    private TextView gearCount;
    private LinearLayout friendRow;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPageTitle("規劃行程");
        content.addView(routeCard());
        content.addView(timeCard());
        content.addView(weatherCard());
        content.addView(gearCard());
        content.addView(friendsCard());
        content.addView(contactCard());

        MaterialButton save = addBottomSecondary("儲存行程", 1f);
        save.setId(R.id.btn_save_trip);
        save.setOnClickListener(v -> save(save));
        MaterialButton go = addBottomPrimary("出發並開啟安全分享", 2f);
        go.setId(R.id.btn_start_trip);
        go.setOnClickListener(v -> startActivity(new Intent(this, TripLiveActivity.class)));
    }

    /** 走路時間（分鐘）＝ 距離 ÷ 2 km/h ＋ 每 300 m 爬升 30 分 / Walking minutes = distance / 2 km/h + 30 min per 300 m */
    static int walkingMinutes(double km, int climbM) {
        return (int) Math.round(km / 2.0 * 60 + climbM / 300.0 * 30);
    }

    static String hhmm(int minutes) {
        return String.format(Locale.US, "%02d:%02d", (minutes / 60) % 24, minutes % 60);
    }

    /**
     * 把「2026/12/19」和「05:00」組成出發時間；格式不對回 null。
     * Combine "2026/12/19" and "05:00" into a start time; null if either is malformed.
     */
    @Nullable
    public static LocalDateTime parseStart(String date, String time) {
        try {
            LocalDate d = LocalDate.parse(date.trim(), DateTimeFormatter.ofPattern("yyyy/M/d"));
            LocalTime t = LocalTime.parse(time.trim(), DateTimeFormatter.ofPattern("H:mm"));
            return LocalDateTime.of(d, t);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    // ===== 儲存 / Save =====
    private void save(MaterialButton button) {
        LocalDateTime start = parseStart(fieldText(dateField), fieldText(timeField));
        if (start == null) {
            Toast.makeText(this, "日期請填 2026/12/19，時間請填 05:00 的格式", Toast.LENGTH_SHORT).show();
            return;
        }
        TripRequest request = new TripRequest();
        request.placeId = PLACE_ID;
        request.title = PLACE_NAME + " " + start.getMonthValue() + "/" + start.getDayOfMonth();
        request.startAt = start.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        request.distanceKm = DISTANCE_KM;
        request.climbM = CLIMB_M;
        request.restMinutes = rest;
        request.companions = companionsText();
        request.gearPacked = packedCount();
        request.gearTotal = GEAR.length;

        button.setEnabled(false);
        button.setText("儲存中…");
        ApiClient.create(TripApi.class).createTrip(request).enqueue(new Callback<Trip>() {
            @Override
            public void onResponse(@NonNull Call<Trip> call, @NonNull Response<Trip> response) {
                if (response.isSuccessful()) {
                    button.setText("已儲存");
                    Toast.makeText(TripPlanActivity.this, "行程已儲存，可以在「我的行程」看到", Toast.LENGTH_SHORT).show();
                } else {
                    failed(button, "儲存失敗（" + response.code() + "），請檢查填寫的內容");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Trip> call, @NonNull Throwable t) {
                failed(button, "連不到後端，行程沒有存起來");
            }
        });
    }

    private void failed(MaterialButton button, String message) {
        button.setEnabled(true);
        button.setText("儲存行程");
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private static String fieldText(@Nullable TextInputEditText field) {
        return field == null || field.getText() == null ? "" : field.getText().toString();
    }

    // 有勾選的同行人，用「、」連起來；沒有就是 null / Selected companions joined by 、, or null
    @Nullable
    private String companionsText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < friends.length; i++) {
            if (going[i]) {
                if (sb.length() > 0) {
                    sb.append("、");
                }
                sb.append(friends[i]);
            }
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private int packedCount() {
        int n = 0;
        for (boolean b : packed) {
            if (b) {
                n++;
            }
        }
        return n;
    }

    // ===== 路線 / Route =====
    private View routeCard() {
        LinearLayout card = card("地點與路線");
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView route = new ImageView(this);
        route.setImageResource(R.drawable.ic_route);
        route.setBackground(Ui.rounded(0xFFEAF0E2, Ui.dp(this, 10)));
        Ui.tint(route, R.color.forest_dark);
        int p = Ui.dp(this, 12);
        route.setPadding(p, p, p, p);
        row.addView(route, new LinearLayout.LayoutParams(Ui.dp(this, 80), Ui.dp(this, 56)));
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(Ui.dp(this, 12), 0, 0, 0);
        t.addView(text("松雪樓 → 合歡山主峰", 16, true, R.color.text_primary));
        t.addView(text("原路來回 · 南投縣仁愛鄉", 12, false, R.color.text_secondary));
        row.addView(t);
        card.addView(row);

        int minutes = walkingMinutes(DISTANCE_KM, CLIMB_M);
        LinearLayout stats = new LinearLayout(this);
        stats.addView(statBox("來回距離", DISTANCE_KM + " km"));
        stats.addView(statBox("爬升", "+" + CLIMB_M + " m"));
        stats.addView(statBox("預估時間", (minutes / 60) + " 時 " + (minutes % 60) + " 分"));
        card.addView(stats, matchWrap(12));
        card.addView(text("預估方式：平地每小時 2 km，每爬升 300 m 多加 30 分鐘。", 12, false, R.color.text_secondary), matchWrap(8));
        MaterialButton add = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        add.setText("＋ 加入下一個地點（例如 石門山）");
        add.setTextColor(Ui.color(this, R.color.forest));
        add.setStrokeColorResource(R.color.moss);
        add.setCornerRadius(Ui.dp(this, 18));
        add.setTextSize(13);
        add.setOnClickListener(v -> Toast.makeText(this, "多地點路線開發中", Toast.LENGTH_SHORT).show());
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 40));
        alp.topMargin = Ui.dp(this, 8);
        card.addView(add, alp);
        return card;
    }

    private View statBox(String label, String value) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackgroundResource(R.drawable.bg_box);
        box.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        TextView l = text(label, 11, false, R.color.text_secondary);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView v = text(value, 15, true, R.color.text_primary);
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        box.addView(l);
        box.addView(v);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
        box.setLayoutParams(lp);
        return box;
    }

    // ===== 時間 / Time =====
    private View timeCard() {
        LinearLayout card = card("時間");
        LinearLayout row = new LinearLayout(this);
        TextInputLayout dateLayout = field("日期", "2026/12/19", InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE);
        dateField = (TextInputEditText) dateLayout.getEditText();
        row.addView(dateLayout, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMarginStart(Ui.dp(this, 10));
        TextInputLayout timeLayout = field("出發", hhmm(START_MINUTES), InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_TIME);
        timeField = (TextInputEditText) timeLayout.getEditText();
        row.addView(timeLayout, tlp);
        card.addView(row, matchWrap(4));
        card.addView(text("休息時間", 13, false, R.color.text_secondary), matchWrap(12));
        ChipGroup rests = new ChipGroup(this);
        rests.setId(R.id.chips_rest);
        rests.setSingleSelection(true);
        rests.setSelectionRequired(true);
        rests.setChipSpacingHorizontal(Ui.dp(this, 6));
        int[] options = {0, 30, 60};
        for (int option : options) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip, rests, false);
            chip.setText(option == 0 ? "不休息" : "+" + option + " 分");
            chip.setChecked(option == rest);
            chip.setOnCheckedChangeListener((b, checked) -> {
                if (checked) {
                    rest = option;
                    updateReturn();
                }
            });
            rests.addView(chip);
        }
        card.addView(rests, matchWrap(6));

        LinearLayout result = new LinearLayout(this);
        result.setGravity(Gravity.CENTER_VERTICAL);
        result.setBackgroundResource(R.drawable.bg_note_verified);
        result.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        result.addView(text("預計下山時間", 13, false, R.color.status_verified_text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        returnTime = text("", 20, true, R.color.status_verified_text);
        returnTime.setId(R.id.text_return_time);
        returnTime.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        result.addView(returnTime);
        card.addView(result, matchWrap(12));
        // 改出發時間時，預計下山時間跟著變 / Update the return time as the start time is edited
        timeField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateReturn();
            }
        });
        updateReturn();
        return card;
    }

    private void updateReturn() {
        LocalDateTime start = parseStart("2026/1/1", fieldText(timeField));
        if (start == null) {
            returnTime.setText("--:--");   // 時間還沒填好 / Time not filled in yet
            return;
        }
        int startMinutes = start.getHour() * 60 + start.getMinute();
        returnTime.setText(hhmm(startMinutes + walkingMinutes(DISTANCE_KM, CLIMB_M) + rest));
    }

    private TextInputLayout field(String hint, String value, int type) {
        TextInputLayout layout = new TextInputLayout(this, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        layout.setHint(hint);
        TextInputEditText edit = new TextInputEditText(layout.getContext());
        edit.setInputType(type);
        edit.setText(value);
        layout.addView(edit);
        return layout;
    }

    // ===== 天氣 / Weather =====
    private View weatherCard() {
        LinearLayout card = card("天氣預報 · 合歡山 12/19");
        LinearLayout hours = new LinearLayout(this);
        int[][] h = {{5, R.drawable.ic_moon, -2}, {6, R.drawable.ic_moon, -1}, {7, R.drawable.ic_sun, 0},
                {8, R.drawable.ic_sun, 3}, {9, R.drawable.ic_cloud, 5}, {10, R.drawable.ic_cloud, 7}};
        for (int[] hour : h) {
            boolean cold = hour[2] <= 0;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setBackground(Ui.rounded(cold ? 0xFFE6EDF2 : Ui.color(this, R.color.background), Ui.dp(this, 10)));
            cell.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            TextView t = text(String.format(Locale.US, "%02d 時", hour[0]), 11, false, R.color.text_secondary);
            t.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.addView(t);
            ImageView icon = new ImageView(this);
            icon.setImageResource(hour[1]);
            Ui.tint(icon, cold ? R.color.sport_water : R.color.status_backfill_dot);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22));
            ilp.setMargins(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            cell.addView(icon, ilp);
            TextView temp = text(hour[2] + "°", 14, true, R.color.text_primary);
            temp.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.addView(temp);
            cell.setContentDescription(hour[0] + " 點 " + hour[2] + " 度");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 2), 0, Ui.dp(this, 2), 0);
            hours.addView(cell, lp);
        }
        card.addView(hours, matchWrap(4));
        card.addView(text("降雨 10% · 風速 15 km/h · 日出 06:28 · 示範資料", 13, false, R.color.text_primary), matchWrap(10));
        TextView warn = text("清晨低於 0°C，步道可能結冰，已在裝備清單加入「冰爪」。", 13, false, R.color.status_backfill_text);
        warn.setBackgroundResource(R.drawable.bg_note_backfill);
        int p = Ui.dp(this, 12);
        warn.setPadding(p, Ui.dp(this, 10), p, Ui.dp(this, 10));
        card.addView(warn, matchWrap(8));
        return card;
    }

    // ===== 裝備 / Gear =====
    private View gearCard() {
        LinearLayout card = card("裝備清單");
        gearCount = text("", 13, false, R.color.text_secondary);
        gearCount.setId(R.id.text_gear_count);
        card.addView(gearCount, matchWrap(0));
        for (int i = 0; i < GEAR.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            MaterialCheckBox box = new MaterialCheckBox(this);
            box.setText(GEAR[i][0]);
            box.setTextSize(15);
            box.setTextColor(Ui.color(this, R.color.text_primary));
            box.setButtonTintList(getColorStateList(R.color.checkbox_tint));
            box.setChecked(packed[i]);
            box.setOnCheckedChangeListener((b, checked) -> {
                packed[index] = checked;
                updateGear();
            });
            row.addView(box, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if ("1".equals(GEAR[i][1])) {
                TextView tag = text("因天氣建議", 11, false, R.color.status_backfill_text);
                tag.setBackgroundResource(R.drawable.bg_tag_backfill);
                tag.setPadding(Ui.dp(this, 8), Ui.dp(this, 2), Ui.dp(this, 8), Ui.dp(this, 2));
                row.addView(tag);
            }
            card.addView(row);
        }
        updateGear();
        return card;
    }

    private void updateGear() {
        gearCount.setText("已準備 " + packedCount() + " / " + GEAR.length);
    }

    // ===== 同行人 / Companions =====
    private View friendsCard() {
        LinearLayout card = card("同行人");
        friendRow = new LinearLayout(this);
        card.addView(friendRow, matchWrap(4));
        renderFriends();
        TextView link = text("想找更多人？改成公開揪團", 13, true, R.color.forest);
        link.setMinHeight(Ui.dp(this, 44));
        link.setGravity(Gravity.CENTER_VERTICAL);
        link.setOnClickListener(v -> startActivity(new Intent(this, GroupCreateActivity.class)));
        card.addView(link, matchWrap(4));
        return card;
    }

    private void renderFriends() {
        friendRow.removeAllViews();
        for (int i = 0; i < friends.length; i++) {
            final int index = i;
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView avatar = Ui.avatar(this, friends[i], DemoData.avatarColor(friends[i]), 44, going[i] ? Ui.color(this, R.color.forest_dark) : 0);
            avatar.setAlpha(going[i] ? 1f : 0.5f);
            col.addView(avatar);
            TextView n = text(friends[i], 12, false, R.color.text_primary);
            n.setGravity(Gravity.CENTER_HORIZONTAL);
            col.addView(n);
            col.setContentDescription(friends[i] + (going[i] ? "，同行" : "，未邀請"));
            col.setOnClickListener(v -> {
                going[index] = !going[index];
                renderFriends();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 60), ViewGroup.LayoutParams.WRAP_CONTENT);
            friendRow.addView(col, lp);
        }
    }

    // ===== 緊急聯絡人 / Emergency contact =====
    private View contactCard() {
        LinearLayout card = card("緊急聯絡人");
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView avatar = Ui.avatar(this, "媽", Ui.color(this, R.color.sand), 40, 0);
        avatar.setTextColor(Ui.color(this, R.color.text_primary));
        row.addView(avatar);
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(Ui.dp(this, 12), 0, 0, 0);
        t.addView(text("媽媽", 15, false, R.color.text_primary));
        t.addView(text("0912-***-678 · 簡訊＋App 通知", 12, false, R.color.text_secondary));
        row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        MaterialButton change = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        change.setText("更換");
        change.setTextColor(Ui.color(this, R.color.text_primary));
        change.setStrokeColorResource(R.color.border);
        change.setCornerRadius(Ui.dp(this, 17));
        row.addView(change, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 40)));
        card.addView(row, matchWrap(4));
        TextView note = text("出發後會傳位置連結給緊急聯絡人。過了預計下山時間會先提醒你，30 分鐘內沒回應才通知對方。", 12, false, R.color.text_secondary);
        note.setLineSpacing(Ui.dp(this, 3), 1f);
        card.addView(note, matchWrap(10));
        return card;
    }

    private LinearLayout card(String title) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        int p = Ui.dp(this, 14);
        card.setPadding(p, p, p, p);
        TextView t = text(title, 15, true, R.color.text_primary);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(t);
        card.setLayoutParams(matchWrap(12));
        return card;
    }
}
