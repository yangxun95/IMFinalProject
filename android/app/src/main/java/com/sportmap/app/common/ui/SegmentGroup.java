package com.sportmap.app.common.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sportmap.app.R;

/**
 * 多選一切換器（沙色底、選中白底粗體），例如排行榜的三種排名。兩個選項的版本見 Segment。
 * Multi-option switch (sand track, selected option white and bold), e.g. the three leaderboard rankings.
 * For two options see Segment.
 */
public final class SegmentGroup {

    /** 切換時呼叫 / Called when the selection changes */
    public interface OnChangeListener {
        void onChange(int position);
    }

    private final TextView[] options;

    /** 在 container 裡建立選項，container 會被設成沙色圓角底 / Builds the options inside container */
    public SegmentGroup(LinearLayout container, String[] labels, int initial, OnChangeListener listener) {
        Context c = container.getContext();
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setBackgroundResource(R.drawable.bg_segment);
        int pad = Ui.dp(c, 3);
        container.setPadding(pad, pad, pad, pad);
        options = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView option = new TextView(c);
            option.setText(labels[i]);
            option.setTextSize(13);
            option.setGravity(Gravity.CENTER);
            option.setOnClickListener(v -> {
                select(index);
                listener.onChange(index);
            });
            container.addView(option, new LinearLayout.LayoutParams(0, Ui.dp(c, 36), 1f));
            options[i] = option;
        }
        select(initial);
    }

    public void select(int position) {
        for (int i = 0; i < options.length; i++) {
            boolean on = i == position;
            options[i].setBackgroundResource(on ? R.drawable.bg_segment_selected : 0);
            options[i].setTypeface(null, on ? Typeface.BOLD : Typeface.NORMAL);
            options[i].setTextColor(Ui.color(options[i].getContext(), on ? R.color.text_primary : R.color.text_secondary));
            options[i].setSelected(on);
        }
    }

    /** 測試用：點某個選項 / For tests: tap an option */
    public void click(int position) {
        options[position].performClick();
    }
}
