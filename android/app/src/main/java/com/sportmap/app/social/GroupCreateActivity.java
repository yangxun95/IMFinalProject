package com.sportmap.app.social;

import android.os.Bundle;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.BaseActivity;

/**
 * 畫面 13 發起揪團（工作包 H）：填表 → 發布成功。目前不會真的存檔，之後由工作包 H 接上後端。
 * Screen 13: create a group-up (work package H): fill in the form → published. Nothing is saved yet;
 * package H connects it to the backend later.
 */
public class GroupCreateActivity extends BaseActivity {

    private static final String[] SCOPE_LABELS = {"好友", "我的社團", "所有人"};
    private static final String[] SCOPE_NOTIFIED = {"你的好友", "社團成員", "附近的使用者"};

    private int max = 8;
    private int scope = 0;
    private boolean published = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_create);

        fillChips(findViewById(R.id.chips_sport), new String[]{"登山", "路跑", "水上", "自行車"}, 0, null);
        fillChips(findViewById(R.id.chips_level), new String[]{"新手友善", "中等", "進階"}, 1, null);
        fillChips(findViewById(R.id.chips_scope), SCOPE_LABELS, 0, i -> scope = i);

        MaterialAutoCompleteTextView place = findViewById(R.id.dropdown_place);
        String[] places = {"合歡山主峰（南投縣）", "七星山（台北市）", "日月潭環湖（南投縣）"};
        place.setSimpleItems(places);
        place.setText(places[0], false);

        findViewById(R.id.btn_minus).setOnClickListener(v -> {
            max = Math.max(2, max - 1);
            renderMax();
        });
        findViewById(R.id.btn_plus).setOnClickListener(v -> {
            max = Math.min(30, max + 1);
            renderMax();
        });
        findViewById(R.id.btn_publish).setOnClickListener(v -> {
            if (published) {
                finish();   // 回到揪團列表 / Back to the group-up list
            } else {
                published = true;
                render();
            }
        });
        findViewById(R.id.btn_restart).setOnClickListener(v -> {
            published = false;
            render();
        });
        renderMax();
        render();
    }

    private interface OnPick {
        void pick(int index);
    }

    private void fillChips(ChipGroup group, String[] labels, int checked, @Nullable OnPick onPick) {
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip, group, false);
            chip.setText(labels[i]);
            chip.setChecked(i == checked);
            if (onPick != null) {
                chip.setOnCheckedChangeListener((b, isChecked) -> {
                    if (isChecked) {
                        onPick.pick(index);
                    }
                });
            }
            group.addView(chip);
        }
    }

    private void renderMax() {
        ((TextView) findViewById(R.id.text_max)).setText(String.valueOf(max));
    }

    private void render() {
        TransitionManager.beginDelayedTransition(findViewById(R.id.create_root), new Fade().setDuration(180));
        findViewById(R.id.group_form).setVisibility(published ? View.GONE : View.VISIBLE);
        findViewById(R.id.group_published).setVisibility(published ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_restart).setVisibility(published ? View.VISIBLE : View.GONE);
        ((MaterialButton) findViewById(R.id.btn_publish)).setText(published ? "回到揪團列表" : "發布揪團");
        CharSequence name = ((TextView) findViewById(R.id.edit_name)).getText();
        ((TextView) findViewById(R.id.text_published)).setText(name + " · 上限 " + max + " 人\n已通知"
                + SCOPE_NOTIFIED[scope] + "，有人報名會通知你。");
    }
}
