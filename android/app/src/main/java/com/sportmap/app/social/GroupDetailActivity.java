package com.sportmap.app.social;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.ui.BaseActivity;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 12 揪團詳情／報名（工作包 H）。按「報名參加」後成員多一個「我」，再按可取消。目前是示範資料。
 * Screen 12: group-up detail and sign-up (work package H). Signing up adds "我" to the members;
 * tapping again cancels. Demo data for now.
 */
public class GroupDetailActivity extends BaseActivity {

    private static final String[] MEMBERS = {"阿哲", "小美", "大熊", "小安", "阿凱", "Mia"};
    private static final int LIMIT = 10;

    private boolean joined = false;
    private LinearLayout content;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_detail);
        content = findViewById(R.id.detail_content);
        findViewById(R.id.btn_join).setOnClickListener(v -> {
            joined = !joined;
            render();
        });
        findViewById(R.id.btn_share).setOnClickListener(v ->
                Toast.makeText(this, "分享功能開發中", Toast.LENGTH_SHORT).show());
        render();
    }

    private void render() {
        content.removeAllViews();

        // 運動 · 難度、標題、發起人 / Sport · level, title, host
        LinearLayout sport = new LinearLayout(this);
        sport.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(this);
        dot.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(dot, Sports.color("HIKE"));
        sport.addView(dot, new LinearLayout.LayoutParams(Ui.dp(this, 8), Ui.dp(this, 8)));
        TextView sportText = text("登山 · 新手友善", 12, false, R.color.text_secondary);
        sportText.setPadding(Ui.dp(this, 6), 0, 0, 0);
        sport.addView(sportText);
        content.addView(sport);
        TextView title = text("12/14 七星山日出團", 24, true, R.color.text_primary);
        title.setPadding(0, Ui.dp(this, 4), 0, 0);
        content.addView(title);
        LinearLayout host = new LinearLayout(this);
        host.setGravity(Gravity.CENTER_VERTICAL);
        host.setPadding(0, Ui.dp(this, 8), 0, 0);
        host.addView(Ui.avatar(this, "阿哲", DemoData.avatarColor("阿哲"), 28, 0));
        TextView hostText = text("阿哲 發起 · 已帶團 7 次", 13, false, R.color.text_primary);
        hostText.setPadding(Ui.dp(this, 8), 0, 0, 0);
        host.addView(hostText);
        content.addView(host);

        // 資訊表 / Info table
        LinearLayout info = card();
        String[][] rows = {{"時間", "12/14 週日 04:30 集合，約 09:00 下山"}, {"集合點", "小油坑停車場（陽明山）"},
                {"路線", "小油坑 → 七星主峰 → 東峰，來回 3.8 km"}, {"難度", "新手友善 · 爬升約 450 m"}, {"打卡地點", "七星山（可點亮地圖）"}};
        for (int i = 0; i < rows.length; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
            row.addView(text(rows[i][0], 14, false, R.color.text_secondary), new LinearLayout.LayoutParams(Ui.dp(this, 72), ViewGroup.LayoutParams.WRAP_CONTENT));
            row.addView(text(rows[i][1], 14, false, R.color.text_primary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            info.addView(row);
            if (i < rows.length - 1) {
                View divider = new View(this);
                divider.setBackgroundColor(Ui.color(this, R.color.divider));
                info.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 1)));
            }
        }
        info.setPadding(Ui.dp(this, 14), Ui.dp(this, 4), Ui.dp(this, 14), Ui.dp(this, 4));
        content.addView(info);

        // 參加成員 / Members
        int count = MEMBERS.length + (joined ? 1 : 0);
        LinearLayout head = new LinearLayout(this);
        head.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 8));
        head.addView(text("參加成員", 15, true, R.color.text_primary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView countText = text(count + " / " + LIMIT + " 人", 13, false, R.color.text_secondary);
        countText.setId(R.id.text_member_count);
        head.addView(countText);
        content.addView(head);
        content.addView(FeedFragment.progressBar(this, count, LIMIT, false));
        ChipGroup avatars = new ChipGroup(this);
        avatars.setChipSpacingHorizontal(Ui.dp(this, 8));
        avatars.setChipSpacingVertical(Ui.dp(this, 8));
        for (String m : MEMBERS) {
            avatars.addView(member(m, false));
        }
        if (joined) {
            avatars.addView(member("我", true));
        }
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = Ui.dp(this, 10);
        content.addView(avatars, alp);

        // 注意事項（警告色）/ Notes (warning colors)
        TextView note = text("注意事項：請攜帶頭燈與保暖衣物。山上清晨約 8°C，下雨會在前一天晚上 8 點通知取消。", 13, false, R.color.status_backfill_text);
        note.setBackgroundResource(R.drawable.bg_note_backfill);
        note.setLineSpacing(Ui.dp(this, 3), 1f);
        int p = Ui.dp(this, 12);
        note.setPadding(p, p, p, p);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 14);
        content.addView(note, nlp);

        // 留言 / Comments
        TextView ch = text("留言 · 2", 15, true, R.color.text_primary);
        ch.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 6));
        content.addView(ch);
        content.addView(comment("小美", "可以從台北車站共乘嗎？"));
        content.addView(comment("阿哲", "可以！我 03:40 從北車出發，還有 2 個位子。"));

        // 報名按鈕：未報名深綠、已報名淡綠框 / Join button: dark green, or outlined light green once joined
        MaterialButton join = findViewById(R.id.btn_join);
        join.setText(joined ? "已報名 · 取消報名" : "報名參加");
        join.setBackgroundTintList(ColorStateList.valueOf(Ui.color(this, joined ? R.color.sage : R.color.forest_dark)));
        join.setTextColor(Ui.color(this, joined ? R.color.forest_dark : R.color.text_on_dark));
        join.setStrokeColor(ColorStateList.valueOf(Ui.color(this, R.color.forest)));
        join.setStrokeWidth(joined ? Ui.dp(this, 1) : 0);
    }

    private View member(String name, boolean me) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.addView(Ui.avatar(this, name, DemoData.avatarColor(name), 40, me ? 0xFFB8862B : 0));
        TextView n = text(name, 11, false, R.color.text_primary);
        n.setGravity(Gravity.CENTER_HORIZONTAL);
        n.setPadding(0, Ui.dp(this, 4), 0, 0);
        col.addView(n);
        col.setMinimumWidth(Ui.dp(this, 48));
        return col;
    }

    private View comment(String who, String body) {
        android.text.SpannableStringBuilder s = new android.text.SpannableStringBuilder(who + "  " + body);
        s.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), 0, who.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView t = text("", 14, false, R.color.text_primary);
        t.setText(s);
        t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        return t;
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 14);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView text(String s, int sp, boolean bold, int colorRes) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(Ui.color(this, colorRes));
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }
}
