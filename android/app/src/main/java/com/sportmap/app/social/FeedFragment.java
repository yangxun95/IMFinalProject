package com.sportmap.app.social;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.ui.Ui;

/**
 * 畫面 9 社群動態（工作包 H）：團體挑戰進度卡＋好友動態（點亮地點、新徽章、揪團、日誌），可按「加油」。
 * 目前是示範資料。
 *
 * Screen 9: social feed (work package H): a group-challenge card plus friend posts (new places, badges,
 * group-ups, journals) that can be cheered. Demo data for now.
 */
public class FeedFragment extends Fragment {

    // 示範資料：作者、動作、時間、內容、附件類型、加油數、留言數
    // Demo data: author, action, time, text, attachment type, cheers, comments
    private static final String[][] POSTS = {
            {"小美", "點亮了 玉山主峰", "3 小時前 · GPS 已驗證", "終於登頂東北亞第一高峰！風超大但值得。", "photo_peak", "12", "3"},
            {"阿哲", "獲得新徽章", "昨天", "花了三個月，自行車東西部各點亮 6 個地點。", "badge", "25", "8"},
            {"阿哲", "發起了揪團", "昨天", "有人要一起看日出嗎？新手友善，會慢慢走。", "group", "4", "2"},
            {"小美", "寫了日誌 墾丁南灣", "11/28", "第一次玩 SUP，跌下水三次。", "photo_sea", "9", "1"},
    };

    private final boolean[] cheered = new boolean[POSTS.length];
    private LinearLayout list;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        list = view.findViewById(R.id.list);
        list.addView(challengeCard());
        for (int i = 0; i < POSTS.length; i++) {
            list.addView(post(i));
        }
    }

    // 團體挑戰進度卡，點了切到「挑戰」分頁 / Challenge progress card; tapping opens the challenge tab
    private View challengeCard() {
        Context c = requireContext();
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_dark_card);
        int p = Ui.dp(c, 16);
        card.setPadding(p, Ui.dp(c, 14), p, Ui.dp(c, 14));
        card.setClickable(true);
        card.setOnClickListener(v -> ((SocialFragment) requireParentFragment()).selectTab(3));

        LinearLayout top = new LinearLayout(c);
        top.addView(light("團體挑戰 · 週末登山社", 12, false, 0.9f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(light("剩 26 天", 12, false, 0.9f));
        card.addView(top);
        TextView title = light("12 月合力點亮 30 個地點", 16, true, 1f);
        title.setPadding(0, Ui.dp(c, 4), 0, Ui.dp(c, 8));
        card.addView(title);
        card.addView(progressRow(c, 18, 30, true));
        return card;
    }

    /** 單純的進度條（不含數字）/ A plain progress bar without a count */
    static ProgressBar progressBar(Context c, int value, int max, boolean dark) {
        ProgressBar bar = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        bar.setProgressDrawable(c.getDrawable(R.drawable.bg_progress));
        bar.setMax(max);
        bar.setProgress(value);
        if (dark) {
            bar.setProgressTintList(ColorStateList.valueOf(Ui.color(c, R.color.surface)));
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(0x40FFFDF8));
        }
        bar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 8)));
        return bar;
    }

    /** 進度條＋數字；dark=true 用在深色卡片上 / Progress bar with a count; dark=true on dark cards */
    static LinearLayout progressRow(Context c, int value, int max, boolean dark) {
        LinearLayout row = new LinearLayout(c);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.addView(progressBar(c, value, max, dark), new LinearLayout.LayoutParams(0, Ui.dp(c, 8), 1f));
        TextView count = new TextView(c);
        count.setText(value + " / " + max);
        count.setTextSize(14);
        count.setTypeface(Typeface.DEFAULT_BOLD);
        count.setTextColor(Ui.color(c, dark ? R.color.text_on_dark : R.color.text_primary));
        count.setPadding(Ui.dp(c, 10), 0, 0, 0);
        row.addView(count);
        return row;
    }

    private TextView light(String s, int sp, boolean bold, float alpha) {
        TextView t = new TextView(requireContext());
        t.setText(s);
        t.setTextSize(sp);
        t.setAlpha(alpha);
        t.setTextColor(Ui.color(requireContext(), R.color.text_on_dark));
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }

    private View post(int index) {
        Context c = requireContext();
        String[] p = POSTS[index];
        View item = LayoutInflater.from(c).inflate(R.layout.item_post, list, false);
        LinearLayout author = item.findViewById(R.id.row_author);
        author.addView(Ui.avatar(c, p[0], DemoData.avatarColor(p[0]), 40, 0), 0);

        SpannableStringBuilder action = new SpannableStringBuilder(p[0] + " " + p[1]);
        action.setSpan(new StyleSpan(Typeface.BOLD), 0, p[0].length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((TextView) item.findViewById(R.id.text_action)).setText(action);
        ((TextView) item.findViewById(R.id.text_when)).setText(p[2]);
        ((TextView) item.findViewById(R.id.text_body)).setText(p[3]);

        FrameLayout attachment = item.findViewById(R.id.frame_attachment);
        if (p[4].startsWith("photo")) {
            attachment.addView(photo(p[4]));
        } else if ("badge".equals(p[4])) {
            attachment.addView(badgeCard());
        } else if ("group".equals(p[4])) {
            attachment.addView(groupCard());
        }

        MaterialButton cheer = item.findViewById(R.id.btn_cheer);
        MaterialButton comment = item.findViewById(R.id.btn_comment);
        comment.setText("留言 " + p[6]);
        comment.setOnClickListener(v -> Toast.makeText(c, "留言功能開發中", Toast.LENGTH_SHORT).show());
        renderCheer(cheer, index);
        cheer.setOnClickListener(v -> {
            cheered[index] = !cheered[index];
            renderCheer(cheer, index);
        });
        return item;
    }

    // 加油：按了變綠底實心愛心，數字 +1 / Cheer: green background, filled heart, count + 1
    private void renderCheer(MaterialButton cheer, int index) {
        Context c = requireContext();
        boolean on = cheered[index];
        int count = Integer.parseInt(POSTS[index][5]) + (on ? 1 : 0);
        cheer.setText("加油 " + count);
        cheer.setIconResource(on ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
        int ink = Ui.color(c, on ? R.color.forest_dark : R.color.text_primary);
        cheer.setIconTint(ColorStateList.valueOf(ink));
        cheer.setTextColor(ink);
        cheer.setBackgroundTintList(ColorStateList.valueOf(Ui.color(c, on ? R.color.sage : R.color.surface)));
        cheer.setContentDescription((on ? "已加油，" : "加油，") + count + " 人");
    }

    private View photo(String name) {
        Context c = requireContext();
        ImageView image = new ImageView(c);
        image.setImageResource("photo_sea".equals(name) ? R.drawable.photo_sea : R.drawable.photo_peak);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundResource(R.drawable.bg_photo);
        image.setClipToOutline(true);
        image.setContentDescription("動態照片");
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 150));
        lp.topMargin = Ui.dp(c, 10);
        image.setLayoutParams(lp);
        return image;
    }

    // 新徽章卡（傳說用金色）/ New-badge card (legendary in gold)
    private View badgeCard() {
        Context c = requireContext();
        LinearLayout card = new LinearLayout(c);
        card.setGravity(android.view.Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.rounded(Ui.color(c, R.color.rarity_legendary_bg), Ui.dp(c, 12)));
        int p = Ui.dp(c, 12);
        card.setPadding(p, p, p, p);
        ImageView icon = new ImageView(c);
        icon.setImageResource(R.drawable.ic_bike);
        icon.setBackgroundResource(R.drawable.bg_circle);
        Ui.tintBackground(icon, R.color.surface);
        Ui.tint(icon, R.color.rarity_legendary);
        int ip = Ui.dp(c, 10);
        icon.setPadding(ip, ip, ip, ip);
        card.addView(icon, new LinearLayout.LayoutParams(Ui.dp(c, 44), Ui.dp(c, 44)));
        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(c, 12), 0, 0, 0);
        TextView name = new TextView(c);
        name.setText("環島騎士");
        name.setTextSize(15);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextColor(Ui.color(c, R.color.text_primary));
        TextView rarity = new TextView(c);
        rarity.setText("傳說 · 全站只有 2% 玩家擁有");
        rarity.setTextSize(12);
        rarity.setTextColor(Ui.color(c, R.color.rarity_legendary));
        texts.addView(name);
        texts.addView(rarity);
        card.addView(texts);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 10);
        card.setLayoutParams(lp);
        return card;
    }

    // 揪團卡，點了進揪團詳情 / Group-up card; opens the group detail
    private View groupCard() {
        Context c = requireContext();
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        int p = Ui.dp(c, 12);
        card.setPadding(p, p, p, p);
        card.setClickable(true);
        card.setOnClickListener(v -> startActivity(new Intent(c, GroupDetailActivity.class)));
        TextView title = new TextView(c);
        title.setText("12/14 七星山日出團");
        title.setTextSize(15);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Ui.color(c, R.color.text_primary));
        TextView info = new TextView(c);
        info.setText("週日 04:30 · 小油坑停車場集合 · 已報名 6 / 10");
        info.setTextSize(12);
        info.setTextColor(Ui.color(c, R.color.text_secondary));
        card.addView(title);
        card.addView(info);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 10);
        card.setLayoutParams(lp);
        return card;
    }
}
