package com.sportmap.app.game;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Ui;

/** 遊戲畫面共用的小元件 / Small building blocks shared by the game screens */
public final class GameUi {

    private GameUi() {
    }

    public static LinearLayout.LayoutParams below(Context c, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, topDp);
        return lp;
    }

    public static TextView text(Context c, String s, int sp, boolean bold, int colorRes) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(Ui.color(c, colorRes));
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }

    public static MaterialButton primary(Context c, String label) {
        MaterialButton b = (MaterialButton) LayoutInflater.from(c).inflate(R.layout.item_primary_button, new LinearLayout(c), false);
        b.setText(label);
        return b;
    }

    public static MaterialButton secondary(Context c, String label) {
        MaterialButton b = new MaterialButton(c, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        b.setText(label);
        b.setTextColor(Ui.color(c, R.color.forest));
        b.setStrokeColorResource(R.color.forest);
        b.setCornerRadius(Ui.dp(c, 25));
        b.setInsetTop(0);
        b.setInsetBottom(0);
        b.setMinimumHeight(Ui.dp(c, 48));
        return b;
    }

    /** 左邊名稱、中間進度條、右邊數值 / A label, a bar and a value in one row */
    public static View bar(Context c, String label, int value, int max, String shown, int colorRes) {
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(text(c, label, 13, false, R.color.text_primary),
                new LinearLayout.LayoutParams(Ui.dp(c, 64), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(progress(c, value, max, colorRes, 12), new LinearLayout.LayoutParams(0, Ui.dp(c, 12), 1));
        TextView end = text(c, shown, 13, false, R.color.text_secondary);
        end.setGravity(Gravity.END);
        row.addView(end, new LinearLayout.LayoutParams(Ui.dp(c, 72), ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    public static ProgressBar progress(Context c, int value, int max, int colorRes, int heightDp) {
        ProgressBar p = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        float r = Ui.dp(c, heightDp) / 2f;
        android.graphics.drawable.ClipDrawable fill = new android.graphics.drawable.ClipDrawable(
                Ui.rounded(Ui.color(c, colorRes), r), Gravity.START, android.graphics.drawable.ClipDrawable.HORIZONTAL);
        android.graphics.drawable.LayerDrawable d = new android.graphics.drawable.LayerDrawable(
                new Drawable[]{Ui.rounded(Ui.color(c, R.color.border), r), fill});
        d.setId(0, android.R.id.background);
        d.setId(1, android.R.id.progress);
        p.setProgressDrawable(d);
        p.setMax(Math.max(1, max));
        p.setProgress(value);
        return p;
    }

    /** 圓角的場景，背景圖填滿 / A rounded scene filled by its background picture */
    public static FrameLayout stage(Context c, int backgroundRes) {
        FrameLayout stage = new FrameLayout(c);
        stage.setBackground(Ui.rounded(Ui.color(c, R.color.sand), Ui.dp(c, 20)));
        stage.setClipToOutline(true);
        ImageView bg = new ImageView(c);
        bg.setImageResource(backgroundRes);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bg.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        stage.addView(bg, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return stage;
    }

    /** 場景上往上飄的字，例如「飼料 +3」/ Text floating up over a scene, such as 飼料 +3 */
    public static void pop(FrameLayout stage, String s) {
        TextView t = text(stage.getContext(), s, 26, true, R.color.text_on_dark);
        t.setGravity(Gravity.CENTER);
        t.setShadowLayer(6, 0, 3, Color.BLACK);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        stage.addView(t, lp);
        t.animate().translationY(-Ui.dp(stage.getContext(), 84)).alpha(0).setStartDelay(150).setDuration(900)
                .withEndAction(() -> stage.removeView(t));
    }

    /** 跳一下 / A little hop */
    public static void hop(View v) {
        float up = -Ui.dp(v.getContext(), 26);
        ObjectAnimator.ofPropertyValuesHolder(v,
                PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 0, up, 0, up / 4, 0)).setDuration(520).start();
    }

    /** 被打到晃一下 / Shakes when hit */
    public static void shake(View v) {
        float d = Ui.dp(v.getContext(), 10);
        ObjectAnimator.ofFloat(v, View.TRANSLATION_X, 0, d, -d, d / 2, 0).setDuration(380).start();
    }

    /** 中間一張圖的對話框：孵化、進化、開寶箱 / A dialog with one picture: hatching, evolving, opening a chest */
    public static AlertDialog dialog(Context c, Drawable art, String title, String message, View extra,
                                     String button, Runnable onButton) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(c, 24);
        box.setPadding(pad, pad, pad, 0);
        ImageView image = new ImageView(c);
        image.setImageDrawable(art);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        box.addView(image, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 180)));
        TextView t = text(c, title, 20, true, R.color.text_primary);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        box.addView(t, below(c, 10));
        TextView m = text(c, message, 15, false, R.color.text_secondary);
        m.setGravity(Gravity.CENTER_HORIZONTAL);
        box.addView(m, below(c, 4));
        if (extra != null) {
            box.addView(extra, below(c, 12));
        }
        AlertDialog d = new MaterialAlertDialogBuilder(c)
                .setView(box)
                .setBackground(Ui.rounded(Ui.color(c, R.color.background), Ui.dp(c, 24)))
                .setCancelable(false)
                .setPositiveButton(button, (x, w) -> onButton.run())
                .create();
        d.show();
        hop(image);
        return d;
    }
}
