package com.sportmap.app.profile;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Rows;
import com.sportmap.app.common.ui.SegmentGroup;
import com.sportmap.app.common.ui.SimplePageActivity;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 19 隱私與雲端同步（工作包 B）：足跡公開範圍、隱私開關、同步狀態與「立即同步」。目前是示範資料。
 * Screen 19: privacy and cloud sync (work package B): footprint visibility, privacy switches,
 * sync status and "Sync now". Demo data for now.
 */
public class PrivacyActivity extends SimplePageActivity {

    private static final String[] SCOPES = {"所有人", "只有好友", "只有我"};
    private static final String[] SCOPE_DESC = {"任何人都能看到你的足跡與日誌", "只有好友能看到你的足跡與日誌", "足跡不公開，排行榜也不會顯示你"};

    private TextView scopeDesc;
    private TextView syncTitle;
    private TextView syncSub;
    private ImageView syncIcon;
    private boolean syncing = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPageTitle("隱私與雲端同步");

        // ===== 隱私 / Privacy =====
        addSection(content, "隱私").setPadding(0, Ui.dp(this, 4), 0, 0);
        LinearLayout scopeCard = Rows.card(this);
        scopeCard.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        scopeCard.addView(text("誰可以看到我的足跡", 15, false, R.color.text_primary));
        LinearLayout segment = new LinearLayout(this);
        segment.setId(R.id.segment_scope);
        scopeDesc = text("", 12, false, R.color.text_secondary);
        new SegmentGroup(segment, SCOPES, 1, i -> scopeDesc.setText(SCOPE_DESC[i]));
        scopeDesc.setText(SCOPE_DESC[1]);
        scopeCard.addView(segment, matchWrap(8));
        scopeCard.addView(scopeDesc, matchWrap(8));
        content.addView(scopeCard);

        LinearLayout privacy = Rows.card(this);
        Rows.addSwitch(privacy, "模糊住家附近的位置", "設定的住家 500 公尺內，地圖不顯示精確位置", true, on -> { });
        Rows.addSwitch(privacy, "在好友排行榜顯示我", "關閉後你仍看得到排行榜", true, on -> { });
        Rows.addSwitch(privacy, "揪團中分享即時位置", "只在揪團活動進行中，分享給同團成員", true, on -> { });
        content.addView(privacy);

        // ===== 雲端同步 / Cloud sync =====
        addSection(content, "雲端同步");
        LinearLayout sync = Rows.card(this);
        sync.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        LinearLayout status = new LinearLayout(this);
        status.setGravity(Gravity.CENTER_VERTICAL);
        syncIcon = new ImageView(this);
        syncIcon.setImageResource(R.drawable.ic_cloud);
        syncIcon.setBackgroundResource(R.drawable.bg_circle);
        int ip = Ui.dp(this, 9);
        syncIcon.setPadding(ip, ip, ip, ip);
        status.addView(syncIcon, new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40)));
        LinearLayout st = new LinearLayout(this);
        st.setOrientation(LinearLayout.VERTICAL);
        st.setPadding(Ui.dp(this, 12), 0, 0, 0);
        syncTitle = text("", 15, true, R.color.text_primary);
        syncTitle.setId(R.id.text_sync_title);
        syncTitle.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        syncSub = text("", 12, false, R.color.text_secondary);
        st.addView(syncTitle);
        st.addView(syncSub);
        status.addView(st, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        MaterialButton now = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        now.setId(R.id.btn_sync_now);
        now.setText("立即同步");
        now.setTextColor(Ui.color(this, R.color.forest));
        now.setStrokeColorResource(R.color.forest);
        now.setCornerRadius(Ui.dp(this, 19));
        now.setOnClickListener(v -> startSync());
        status.addView(now, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 44)));
        sync.addView(status);

        LinearLayout numbers = new LinearLayout(this);
        String[][] stats = {{"86", "打卡紀錄"}, {"412", "照片"}, {"1.2 GB", "雲端用量"}};
        for (String[] s : stats) {
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER_HORIZONTAL);
            box.setBackgroundResource(R.drawable.bg_box);
            box.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            TextView value = text(s[0], 15, true, R.color.text_primary);
            value.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView label = text(s[1], 11, false, R.color.text_secondary);
            label.setGravity(Gravity.CENTER_HORIZONTAL);
            box.addView(value);
            box.addView(label);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (numbers.getChildCount() > 0) {
                lp.setMarginStart(Ui.dp(this, 8));
            }
            numbers.addView(box, lp);
        }
        sync.addView(numbers, matchWrap(12));
        TextView restore = text("換新手機時登入同一個帳號，就會自動還原所有足跡、照片與徽章。", 12, false, R.color.text_secondary);
        sync.addView(restore, matchWrap(10));
        content.addView(sync);

        LinearLayout options = Rows.card(this);
        Rows.addSwitch(options, "自動備份", "打卡與日誌儲存後自動上傳", true, on -> { });
        Rows.addSwitch(options, "只在 Wi‑Fi 上傳照片", "節省行動數據，山上訊號差時會先存在手機", true, on -> { });
        content.addView(options);

        LinearLayout actions = Rows.card(this);
        actions.addView(actionRow("匯出我的資料（GPX＋照片）", R.color.text_primary));
        Rows.addDivider(actions);
        actions.addView(actionRow("刪除帳號", R.color.status_backfill_text));
        content.addView(actions);

        renderSync();
    }

    private TextView actionRow(String label, int colorRes) {
        TextView t = text(label, 15, false, colorRes);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setMinHeight(Ui.dp(this, 50));
        t.setBackgroundResource(android.R.drawable.list_selector_background);
        t.setOnClickListener(v -> Toast.makeText(this, label + " 功能開發中", Toast.LENGTH_SHORT).show());
        return t;
    }

    // 立即同步：1.5 秒的同步中狀態後回到已同步 / Sync now: 1.5 s "syncing" state, then synced
    private void startSync() {
        if (syncing) {
            return;
        }
        syncing = true;
        renderSync();
        handler.postDelayed(() -> {
            syncing = false;
            renderSync();
        }, 1500);
    }

    private void renderSync() {
        syncTitle.setText(syncing ? "同步中…" : "已同步");
        syncSub.setText(syncing ? "正在上傳 3 張照片" : "上次同步：剛剛");
        Ui.tintBackground(syncIcon, syncing ? R.color.status_backfill_bg : R.color.sage);
        Ui.tint(syncIcon, syncing ? R.color.status_backfill_text : R.color.forest_dark);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
