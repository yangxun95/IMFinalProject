package com.sportmap.app.auth;

import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * 註冊、登入共用的輸入框建立工具。
 * Helpers for the input fields shared by sign-up and login.
 */
final class Fields {

    private Fields() {
    }

    /** 外框輸入框；password=true 會有顯示／隱藏密碼的眼睛圖示 / Outlined field; password adds a show/hide toggle */
    static TextInputLayout outlined(Context c, String hint, int inputType, boolean password) {
        TextInputLayout layout = new TextInputLayout(c, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        layout.setHint(hint);
        TextInputEditText edit = new TextInputEditText(layout.getContext());
        edit.setInputType(password ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD : inputType);
        edit.setSingleLine(true);
        layout.addView(edit);
        if (password) {
            layout.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        }
        return layout;
    }

    static String text(TextInputLayout layout) {
        CharSequence s = layout.getEditText() == null ? null : layout.getEditText().getText();
        return s == null ? "" : s.toString();
    }

    /** 文字改變就呼叫 / Calls back on every text change */
    static void onChange(TextInputLayout layout, Runnable r) {
        if (layout.getEditText() == null) {
            return;
        }
        layout.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                r.run();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}
