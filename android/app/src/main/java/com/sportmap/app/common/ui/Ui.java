package com.sportmap.app.common.ui;

import android.content.Context;
import android.content.res.ColorStateList;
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
}
