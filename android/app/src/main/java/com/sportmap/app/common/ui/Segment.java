package com.sportmap.app.common.ui;

import android.graphics.Typeface;
import android.view.View;
import android.widget.TextView;

import com.sportmap.app.R;

/**
 * 兩段式切換器（例如「日誌／統計」），用 res/layout/view_segment.xml。
 * Two-option switch such as "Journal / Stats", built on res/layout/view_segment.xml.
 */
public final class Segment {

    /** 切換時呼叫，position 是 0 或 1 / Called on change; position is 0 or 1 */
    public interface OnChangeListener {
        void onChange(int position);
    }

    private final TextView left;
    private final TextView right;

    public Segment(View root, String leftText, String rightText, OnChangeListener listener) {
        left = root.findViewById(R.id.segment_left);
        right = root.findViewById(R.id.segment_right);
        left.setText(leftText);
        right.setText(rightText);
        left.setOnClickListener(v -> {
            select(0);
            listener.onChange(0);
        });
        right.setOnClickListener(v -> {
            select(1);
            listener.onChange(1);
        });
    }

    // 選中的一段白底粗體 / The selected option is white and bold
    public void select(int position) {
        style(left, position == 0);
        style(right, position == 1);
    }

    private static void style(TextView option, boolean selected) {
        option.setBackgroundResource(selected ? R.drawable.bg_segment_selected : 0);
        option.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
        option.setTextColor(Ui.color(option.getContext(), selected ? R.color.text_primary : R.color.text_secondary));
        option.setSelected(selected);
    }
}
