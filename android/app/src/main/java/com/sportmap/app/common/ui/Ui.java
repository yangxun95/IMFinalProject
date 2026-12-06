package com.sportmap.app.common.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.sportmap.app.R;

/**
 * 畫面上常用的小工具 / Small helpers used across screens.
 */
public final class Ui {

    private Ui() {
    }

    // dp 換成像素 / Convert dp to pixels
    public static int dp(Context context, float dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    // 取得顏色 / Get a color value
    public static int color(Context context, int colorRes) {
        return ContextCompat.getColor(context, colorRes);
    }

    // 圖示上色 / Tint an icon
    public static void tint(ImageView view, int colorRes) {
        ImageViewCompat.setImageTintList(view, ColorStateList.valueOf(color(view.getContext(), colorRes)));
    }

    // 背景上色（例如圓形底）/ Tint a background, e.g. a circle
    public static void tintBackground(View view, int colorRes) {
        view.setBackgroundTintList(ColorStateList.valueOf(color(view.getContext(), colorRes)));
    }

    /**
     * 驗證標籤：已驗證用成功色，補登用警告色，一定附文字。
     * Verification tag: success colors when verified, warning colors for backfill; always with text.
     */
    public static void verifyTag(TextView tag, boolean verified, String text) {
        tag.setText(text);
        tag.setBackgroundResource(verified ? R.drawable.bg_tag_verified : R.drawable.bg_tag_backfill);
        tag.setTextColor(color(tag.getContext(), verified ? R.color.status_verified_text : R.color.status_backfill_text));
    }

    /**
     * 圓形頭像：彩色底＋名字第一個字；ringColor 不是 0 時加 3dp 外框（例如排行榜金銀銅）。
     * Round avatar: colored circle with the first character of the name; adds a 3dp ring when ringColor != 0.
     */
    public static TextView avatar(Context context, String name, int fillColor, int sizeDp, int ringColor) {
        TextView t = new TextView(context);
        t.setText(name.substring(0, 1));
        t.setGravity(Gravity.CENTER);
        t.setTextColor(color(context, R.color.text_on_dark));
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextSize(sizeDp >= 56 ? 22 : sizeDp >= 40 ? 15 : 12);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(fillColor);
        if (ringColor != 0) {
            bg.setStroke(dp(context, 3), ringColor);
        }
        t.setBackground(bg);
        t.setContentDescription(name);
        int size = dp(context, sizeDp);
        t.setLayoutParams(new android.view.ViewGroup.LayoutParams(size, size));
        return t;
    }

    /** 圓角色塊（標籤、進度條底）/ Rounded color block for tags and bars */
    public static GradientDrawable rounded(int fillColor, float radiusPx) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(radiusPx);
        return bg;
    }
}
