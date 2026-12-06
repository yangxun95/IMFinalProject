package com.sportmap.app.common.ui;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.R;

/**
 * 用 activity_simple_page.xml 的子畫面父類別，提供常用的加內容小工具。
 * Base for sub-screens built on activity_simple_page.xml, with helpers for adding content.
 */
public abstract class SimplePageActivity extends BaseActivity {

    protected LinearLayout content;
    protected LinearLayout top;
    protected LinearLayout bottom;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_page);
        content = findViewById(R.id.page_content);
        top = findViewById(R.id.page_top);
        bottom = findViewById(R.id.page_bottom);
    }

    protected void setPageTitle(String title) {
        ((TextView) findViewById(R.id.text_page_title)).setText(title);
    }

    /** 一般文字 / Plain text */
    protected TextView text(String s, int sp, boolean bold, int colorRes) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(Ui.color(this, colorRes));
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }

    /** 加一個區塊標題（上方留 16dp）/ Add a section heading with 16dp above */
    protected TextView addSection(LinearLayout parent, String s) {
        TextView t = text(s, 15, true, R.color.text_primary);
        t.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 2));
        parent.addView(t);
        return t;
    }

    /** 底部主要按鈕（深綠）/ Primary button in the bottom bar */
    protected MaterialButton addBottomPrimary(String label, float weight) {
        MaterialButton b = (MaterialButton) LayoutInflater.from(this).inflate(R.layout.item_primary_button, bottom, false);
        b.setText(label);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 50), weight);
        lp.setMargins(bottom.getChildCount() > 0 ? Ui.dp(this, 10) : 0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        bottom.addView(b, lp);
        return b;
    }

    /** 底部次要按鈕（綠框）/ Secondary (outlined) button in the bottom bar */
    protected MaterialButton addBottomSecondary(String label, float weight) {
        MaterialButton b = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        b.setText(label);
        b.setTextColor(Ui.color(this, R.color.forest));
        b.setStrokeColorResource(R.color.forest);
        b.setCornerRadius(Ui.dp(this, 25));
        b.setTextSize(15);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 50), weight);
        lp.setMargins(bottom.getChildCount() > 0 ? Ui.dp(this, 10) : 0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        bottom.addView(b, lp);
        return b;
    }

    protected LinearLayout.LayoutParams matchWrap(int topMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, topMarginDp);
        return lp;
    }
}
