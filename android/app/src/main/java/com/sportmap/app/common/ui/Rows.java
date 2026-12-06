package com.sportmap.app.common.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.sportmap.app.R;

/**
 * 設定頁常用的列：開關列、分隔線、白色卡片容器。
 * Rows used on settings screens: switch rows, dividers and white card containers.
 */
public final class Rows {

    private Rows() {
    }

    /** 開關改變時呼叫 / Called when a switch changes */
    public interface OnToggle {
        void onToggle(boolean on);
    }

    /** 白色卡片容器（16dp 圓角、左右 14dp 內距）/ White card container */
    public static LinearLayout card(Context c) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(Ui.dp(c, 14), Ui.dp(c, 2), Ui.dp(c, 14), Ui.dp(c, 2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 12);
        card.setLayoutParams(lp);
        return card;
    }

    /**
     * 在 card 裡加一列開關；不是第一列時先加分隔線。回傳開關本身。
     * Adds a switch row to card (with a divider if it is not the first row); returns the switch.
     */
    public static MaterialSwitch addSwitch(LinearLayout card, String title, String desc, boolean on, OnToggle onToggle) {
        Context c = card.getContext();
        if (card.getChildCount() > 0) {
            addDivider(card);
        }
        View row = LayoutInflater.from(c).inflate(R.layout.item_switch_row, card, false);
        ((TextView) row.findViewById(R.id.text_title)).setText(title);
        TextView d = row.findViewById(R.id.text_desc);
        d.setText(desc);
        d.setVisibility(desc == null || desc.isEmpty() ? View.GONE : View.VISIBLE);
        MaterialSwitch sw = row.findViewById(R.id.switch_toggle);
        sw.setChecked(on);
        sw.setContentDescription(title);
        sw.setOnCheckedChangeListener((b, checked) -> onToggle.onToggle(checked));
        // 點整列也能切換 / Tapping the whole row toggles too
        row.setOnClickListener(v -> sw.toggle());
        card.addView(row);
        return sw;
    }

    public static void addDivider(LinearLayout card) {
        Context c = card.getContext();
        View divider = new View(c);
        divider.setBackgroundColor(Ui.color(c, R.color.divider));
        card.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 1)));
    }
}
