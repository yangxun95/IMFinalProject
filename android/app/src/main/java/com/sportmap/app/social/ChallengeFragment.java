package com.sportmap.app.social;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 14 團體挑戰（工作包 H）：合力達標的主挑戰、成員貢獻、其他挑戰（可加入）。目前是示範資料。
 * Screen 14: group challenges (work package H): the main team goal, member contributions and
 * other challenges that can be joined. Demo data for now.
 */
public class ChallengeFragment extends Fragment {

    // 成員貢獻（只算已驗證、同地點只算第一次）/ Contributions (verified only, first visit per place)
    private static final String[][] MEMBERS = {{"阿哲", "5"}, {"小美", "4"}, {"我", "3"}, {"大熊", "3"}, {"小安", "2"}, {"阿凱", "1"}};

    private LinearLayout list;
    private boolean joinedNewYear = false;
    private LinearLayout others;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        list = view.findViewById(R.id.list);
        list.addView(mainChallenge());
        list.addView(contributions());
        TextView heading = text("其他挑戰", 15, true, R.color.text_primary);
        heading.setPadding(0, Ui.dp(requireContext(), 16), 0, 0);
        list.addView(heading);
        others = new LinearLayout(requireContext());
        others.setOrientation(LinearLayout.VERTICAL);
        list.addView(others);
        renderOthers();
    }

    // 主挑戰（深色卡）/ Main challenge (dark card)
    private View mainChallenge() {
        Context c = requireContext();
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_dark_card);
        int p = Ui.dp(c, 16);
        card.setPadding(p, p, p, p);

        LinearLayout top = new LinearLayout(c);
        top.addView(light("合力達標 · 週末登山社 · 12 人", 12, false, 0.9f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(light("剩 26 天", 12, false, 0.9f));
        card.addView(top);
        TextView title = light("12 月合力點亮 30 個地點", 20, true, 1f);
        title.setPadding(0, Ui.dp(c, 6), 0, Ui.dp(c, 12));
        card.addView(title);
        card.addView(FeedFragment.progressRow(c, 18, 30, true));
        TextView forecast = light("照目前速度（每天 3.6 個），預計 12/9 就能達標。", 13, false, 0.9f);
        forecast.setPadding(0, Ui.dp(c, 10), 0, 0);
        card.addView(forecast);

        LinearLayout reward = new LinearLayout(c);
        reward.setGravity(Gravity.CENTER_VERTICAL);
        reward.setBackground(Ui.rounded(0x1FFFFDF8, Ui.dp(c, 12)));
        int rp = Ui.dp(c, 12);
        reward.setPadding(rp, Ui.dp(c, 10), rp, Ui.dp(c, 10));
        ImageView icon = new ImageView(c);
        icon.setImageResource(R.drawable.ic_team);
        icon.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(icon, R.color.rarity_rare_bg);
        Ui.tint(icon, R.color.rarity_rare);
        int ip = Ui.dp(c, 9);
        icon.setPadding(ip, ip, ip, ip);
        reward.addView(icon, new LinearLayout.LayoutParams(Ui.dp(c, 40), Ui.dp(c, 40)));
        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(c, 12), 0, 0, 0);
        texts.addView(light("達標後全員獲得", 12, false, 0.9f));
        texts.addView(light("同心協力徽章 · 稀有", 15, true, 1f));
        reward.addView(texts);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(c, 12);
        card.addView(reward, rlp);
        return card;
    }

    // 成員貢獻長條（單一顏色，自己那列淡綠底）/ Contribution bars (single color; own row highlighted)
    private View contributions() {
        Context c = requireContext();
        LinearLayout card = cardBox();
        card.addView(text("成員貢獻", 15, true, R.color.text_primary));
        TextView sub = text("只計算已驗證的打卡；同一地點只算第一次", 12, false, R.color.text_secondary);
        sub.setPadding(0, Ui.dp(c, 2), 0, Ui.dp(c, 8));
        card.addView(sub);
        int max = Integer.parseInt(MEMBERS[0][1]);
        for (String[] m : MEMBERS) {
            boolean me = "我".equals(m[0]);
            int n = Integer.parseInt(m[1]);
            LinearLayout row = new LinearLayout(c);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int p = Ui.dp(c, 6);
            row.setPadding(p, Ui.dp(c, 4), p, Ui.dp(c, 4));
            if (me) {
                row.setBackground(Ui.rounded(Ui.color(c, R.color.sage), Ui.dp(c, 8)));
            }
            row.addView(Ui.avatar(c, m[0], DemoData.avatarColor(m[0]), 28, 0));
            TextView name = text(m[0], 13, me, R.color.text_primary);
            name.setPadding(Ui.dp(c, 8), 0, 0, 0);
            row.addView(name, new LinearLayout.LayoutParams(Ui.dp(c, 52), ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout track = new LinearLayout(c);
            View fill = new View(c);
            float r = Ui.dp(c, 4);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(Ui.color(c, R.color.forest));
            bg.setCornerRadii(new float[]{0, 0, r, r, r, r, 0, 0});
            fill.setBackground(bg);
            track.addView(fill, new LinearLayout.LayoutParams(0, Ui.dp(c, 12), n));
            track.addView(new View(c), new LinearLayout.LayoutParams(0, Ui.dp(c, 12), max - n));
            row.addView(track, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView count = text(m[1], 13, true, R.color.text_primary);
            count.setGravity(Gravity.END);
            row.addView(count, new LinearLayout.LayoutParams(Ui.dp(c, 24), ViewGroup.LayoutParams.WRAP_CONTENT));
            card.addView(row);
        }
        return card;
    }

    private void renderOthers() {
        Context c = requireContext();
        others.removeAllViews();
        // 已參加：好友圈月距離 / Joined: friends' monthly distance
        LinearLayout a = cardBox();
        a.addView(headerRow("好友圈 · 8 人", "剩 26 天"));
        a.addView(title("12 月合計移動 500 km"));
        a.addView(FeedFragment.progressRow(c, 312, 500, false));
        others.addView(a);

        // 未參加時顯示「加入」，加入後變進度條 / Shows "Join" until joined, then a progress bar
        LinearLayout b = cardBox();
        b.addView(headerRow("全站活動", "12/20 開始"));
        b.addView(title("跨年衝刺：合力點亮 22 縣市"));
        if (joinedNewYear) {
            b.addView(FeedFragment.progressRow(c, 0, 22, false));
        } else {
            LinearLayout row = new LinearLayout(c);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(text("和隊友一起在跨年前蓋滿集章冊", 13, false, R.color.text_secondary),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            MaterialButton join = (MaterialButton) LayoutInflater.from(c).inflate(R.layout.item_primary_button, row, false);
            join.setId(R.id.btn_join_challenge);
            join.setText("加入");
            ViewGroup.LayoutParams jlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 40));
            join.setMinHeight(Ui.dp(c, 40));
            join.setOnClickListener(v -> {
                joinedNewYear = true;
                renderOthers();
            });
            row.addView(join, jlp);
            b.addView(row);
        }
        others.addView(b);
    }

    private LinearLayout headerRow(String left, String right) {
        LinearLayout row = new LinearLayout(requireContext());
        row.addView(text(left, 12, false, R.color.text_secondary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text(right, 12, false, R.color.text_secondary));
        return row;
    }

    private TextView title(String s) {
        TextView t = text(s, 16, true, R.color.text_primary);
        t.setPadding(0, Ui.dp(requireContext(), 4), 0, Ui.dp(requireContext(), 8));
        return t;
    }

    private LinearLayout cardBox() {
        Context c = requireContext();
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        int p = Ui.dp(c, 14);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 12);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView light(String s, int sp, boolean bold, float alpha) {
        TextView t = text(s, sp, bold, R.color.text_on_dark);
        t.setAlpha(alpha);
        return t;
    }

    private TextView text(String s, int sp, boolean bold, int colorRes) {
        TextView t = new TextView(requireContext());
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(Ui.color(requireContext(), colorRes));
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }
}
