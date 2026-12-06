package com.sportmap.app.profile;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.ui.SimplePageActivity;
import com.sportmap.app.common.ui.Ui;

import java.util.ArrayList;
import java.util.List;

/**
 * 畫面 16 編輯個人資料（工作包 B）：頭像、暱稱、自我介紹、常玩運動（複選）、稱號（單選）、
 * 紀念牆精選徽章（最多 3 枚，數字是順序）。目前按「儲存」不會真的存檔。
 *
 * Screen 16: edit profile (work package B): avatar, nickname, bio, favorite sports (multi), title (single),
 * featured badges (up to three, numbered by order). "Save" does not persist anything yet.
 */
public class ProfileEditActivity extends SimplePageActivity {

    private static final String[] BADGES = {"雪季限定", "百岳初登", "夜行者", "初次點亮"};
    private static final int[] BADGE_ICONS = {R.drawable.ic_snow, R.drawable.ic_mountain, R.drawable.ic_moon, R.drawable.ic_pin_outline};
    private static final int[] BADGE_INK = {R.color.rarity_epic, R.color.rarity_rare, R.color.rarity_common, R.color.rarity_common};
    private static final int[] BADGE_BG = {R.color.rarity_epic_bg, R.color.rarity_rare_bg, R.color.rarity_common_bg, R.color.rarity_common_bg};

    private final List<String> featured = new ArrayList<>(List.of("雪季限定", "百岳初登", "夜行者"));
    private GridLayout badgeGrid;
    private TextView badgeTitle;
    private TextView badgeHint;
    private MaterialButton save;
    private boolean warn = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPageTitle("編輯個人資料");

        // 頭像＋更換 / Avatar and change button
        LinearLayout avatarRow = new LinearLayout(this);
        avatarRow.setGravity(Gravity.CENTER_VERTICAL);
        avatarRow.addView(Ui.avatar(this, "山林小徑", DemoData.avatarColor("我"), 72, 0));
        MaterialButton change = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        change.setText("更換頭像");
        change.setTextColor(Ui.color(this, R.color.forest));
        change.setStrokeColorResource(R.color.forest);
        change.setCornerRadius(Ui.dp(this, 19));
        change.setOnClickListener(v -> Toast.makeText(this, "選擇照片功能開發中", Toast.LENGTH_SHORT).show());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 44));
        clp.setMarginStart(Ui.dp(this, 14));
        avatarRow.addView(change, clp);
        content.addView(avatarRow, matchWrap(6));

        content.addView(input("暱稱", "山林小徑", false), matchWrap(16));
        content.addView(input("自我介紹", "週末爬山、平日晨跑。目標是蓋滿 22 縣市的章！", true), matchWrap(12));

        addSection(content, "常玩的運動（可複選）");
        ChipGroup sports = chips(new String[]{"登山", "路跑", "水上", "自行車"}, false);
        ((Chip) sports.getChildAt(0)).setChecked(true);
        ((Chip) sports.getChildAt(1)).setChecked(true);
        content.addView(sports, matchWrap(6));

        addSection(content, "配戴稱號");
        ChipGroup titles = chips(new String[]{"北台灣山友", "雪地行者", "破曉跑者"}, true);
        ((Chip) titles.getChildAt(0)).setChecked(true);
        content.addView(titles, matchWrap(6));

        badgeTitle = addSection(content, "");
        badgeGrid = new GridLayout(this);
        badgeGrid.setColumnCount(4);
        content.addView(badgeGrid, matchWrap(8));
        badgeHint = text("", 12, false, R.color.text_secondary);
        content.addView(badgeHint, matchWrap(6));
        renderBadges();

        save = addBottomPrimary("儲存", 1f);
        save.setOnClickListener(v -> {
            save.setText("已儲存");
            save.setBackgroundTintList(ColorStateList.valueOf(Ui.color(this, R.color.forest)));
        });
    }

    private TextInputLayout input(String hint, String value, boolean multi) {
        TextInputLayout layout = new TextInputLayout(this, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        layout.setHint(hint);
        TextInputEditText edit = new TextInputEditText(layout.getContext());
        edit.setText(value);
        if (multi) {
            edit.setMinLines(3);
            edit.setGravity(Gravity.TOP);
        }
        edit.addTextChangedListener(new SimpleWatcher(this::markUnsaved));
        layout.addView(edit);
        return layout;
    }

    private ChipGroup chips(String[] labels, boolean single) {
        ChipGroup group = new ChipGroup(this);
        group.setSingleSelection(single);
        group.setSelectionRequired(single);
        group.setChipSpacingHorizontal(Ui.dp(this, 6));
        for (String label : labels) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip, group, false);
            chip.setText(label);
            chip.setOnCheckedChangeListener((b, c) -> markUnsaved());
            group.addView(chip);
        }
        return group;
    }

    private void markUnsaved() {
        if (save != null) {
            save.setText("儲存");
            save.setBackgroundTintList(ColorStateList.valueOf(Ui.color(this, R.color.forest_dark)));
        }
    }

    // 精選徽章：點一下加入／移除，已滿 3 枚就提示 / Featured badges: tap to add or remove; warn when three are chosen
    private void renderBadges() {
        badgeTitle.setText("紀念牆精選徽章（已選 " + featured.size() + " / 3）");
        badgeHint.setText(warn ? "最多選 3 枚，請先取消一枚再選。" : "點選徽章加入或移除，數字是在紀念牆上的順序。");
        badgeHint.setTextColor(Ui.color(this, warn ? R.color.status_backfill_text : R.color.text_secondary));
        badgeGrid.removeAllViews();
        for (int i = 0; i < BADGES.length; i++) {
            final String name = BADGES[i];
            int order = featured.indexOf(name);
            boolean on = order >= 0;

            FrameLayout tile = new FrameLayout(this);
            tile.setBackgroundResource(on ? R.drawable.bg_card_selected : R.drawable.bg_card);
            tile.setClickable(true);
            tile.setFocusable(true);
            tile.setContentDescription(name + (on ? "，已選第 " + (order + 1) + " 個" : "，未選"));
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            col.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
            ImageView icon = new ImageView(this);
            icon.setImageResource(BADGE_ICONS[i]);
            icon.setBackgroundResource(R.drawable.bg_circle);
            Ui.tintBackground(icon, BADGE_BG[i]);
            Ui.tint(icon, BADGE_INK[i]);
            int p = Ui.dp(this, 10);
            icon.setPadding(p, p, p, p);
            col.addView(icon, new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40)));
            TextView n = text(name, 12, true, R.color.text_primary);
            n.setGravity(Gravity.CENTER_HORIZONTAL);
            n.setPadding(0, Ui.dp(this, 4), 0, 0);
            col.addView(n);
            tile.addView(col);
            if (on) {
                TextView num = text(String.valueOf(order + 1), 11, true, R.color.text_on_dark);
                num.setGravity(Gravity.CENTER);
                num.setBackgroundResource(R.drawable.bg_circle);
                Ui.tintBackground(num, R.color.forest);
                FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(Ui.dp(this, 18), Ui.dp(this, 18), Gravity.TOP | Gravity.END);
                nlp.setMargins(0, Ui.dp(this, 6), Ui.dp(this, 6), 0);
                tile.addView(num, nlp);
            }
            tile.setOnClickListener(v -> {
                if (featured.contains(name)) {
                    featured.remove(name);
                    warn = false;
                } else if (featured.size() >= 3) {
                    warn = true;
                } else {
                    featured.add(name);
                    warn = false;
                }
                markUnsaved();
                renderBadges();
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            int m = Ui.dp(this, 4);
            lp.setMargins(m, m, m, m);
            badgeGrid.addView(tile, lp);
        }
    }

    /** 測試用 / For tests */
    public List<String> getFeatured() {
        return featured;
    }

    /** 文字改變時呼叫 / Calls back whenever text changes */
    private static final class SimpleWatcher implements android.text.TextWatcher {
        private final Runnable onChange;

        SimpleWatcher(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            onChange.run();
        }

        @Override
        public void afterTextChanged(android.text.Editable s) {
        }
    }
}
