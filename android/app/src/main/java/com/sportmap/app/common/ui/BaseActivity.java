package com.sportmap.app.common.ui;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.sportmap.app.R;

/**
 * 所有子畫面（地點詳情、打卡…）的共用父類別：
 * 1. 讓出狀態列和導覽列的空間（Android 15 全螢幕）
 * 2. 版面裡 id 為 btn_back 的按鈕會自動變成「返回」
 *
 * Base class for every sub-screen:
 * 1. pads for the status and navigation bars (Android 15 edge-to-edge)
 * 2. a view with id btn_back automatically acts as "back"
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    public void setContentView(int layoutResId) {
        super.setContentView(layoutResId);
        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        View back = findViewById(R.id.btn_back);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
}
