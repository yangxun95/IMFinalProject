package com.sportmap.app.social;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.ui.SegmentGroup;
import com.sportmap.app.common.ui.Ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 畫面 10 好友排行榜（工作包 H）：點亮地點／本週距離／本月距離，只算已驗證打卡。目前是示範資料。
 * Screen 10: friend leaderboard (work package H): places lit / distance this week / this month,
 * counting verified check-ins only. Demo data for now.
 */
public class LeaderboardFragment extends Fragment {

    private static final String[] METRICS = {"點亮地點", "本週距離", "本月距離"};
    private static final String[] PERIODS = {"累積", "11/23–11/29", "2026 年 11 月"};
    // 每位好友：點亮地點、本週 km、本月 km（順序同 DemoData.FRIENDS）
    // Per friend: places lit, km this week, km this month (same order as DemoData.FRIENDS)
    private static final double[][] VALUES = {
            {42, 41.2, 186}, {37, 32.5, 120}, {31, 9.8, 40}, {23, 17.5, 68},
            {19, 12.0, 52}, {12, 24.0, 95}, {8, 5.2, 22}, {5, 0, 10}};

    // 前三名外框：金、銀、銅；台座由深到淺 / Top-three rings: gold, silver, bronze; podium dark to light
    private static final int[] RINGS = {0xFFB8862B, 0xFF9AA0A6, 0xFFA86B3C};
    private static final int[] BLOCKS = {0xFF1F3B26, 0xFF2F5D3A, 0xFF4F7A58};
    private static final int[] BLOCK_HEIGHTS = {96, 72, 56};

    private LinearLayout list;
    private LinearLayout board;
    private int metric = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        list = view.findViewById(R.id.list);
        LinearLayout segment = new LinearLayout(requireContext());
        segment.setId(R.id.segment_metric);
        new SegmentGroup(segment, METRICS, 0, position -> {
            metric = position;
            render();
        });
        list.addView(segment);
        board = new LinearLayout(requireContext());
        board.setOrientation(LinearLayout.VERTICAL);
        list.addView(board);
        render();
    }

    private void render() {
        Context c = requireContext();
        board.removeAllViews();
        board.setAlpha(0f);
        board.animate().alpha(1f).setDuration(180).start();

        TextView note = text("好友圈 8 人 · " + PERIODS[metric] + " · 只計算已驗證的打卡，補登不列入", 12, false, R.color.text_secondary);
        note.setPadding(0, Ui.dp(c, 10), 0, Ui.dp(c, 6));
        board.addView(note);

        // 依目前項目由大到小排序 / Sort by the current metric, largest first
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < DemoData.FRIENDS.length; i++) {
            order.add(i);
        }
        order.sort((a, b) -> Double.compare(VALUES[b][metric], VALUES[a][metric]));

        // 頒獎台：第 2、1、3 名 / Podium in the order 2nd, 1st, 3rd
        LinearLayout podium = new LinearLayout(c);
        podium.setGravity(Gravity.BOTTOM);
        podium.setPadding(0, Ui.dp(c, 6), 0, 0);
        for (int rank : new int[]{1, 0, 2}) {
            podium.addView(podiumColumn(order.get(rank), rank), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (rank != 2) {
                podium.addView(new View(c), new LinearLayout.LayoutParams(Ui.dp(c, 10), 1));
            }
        }
        board.addView(podium);

        // 第 4 名以後 / Fourth place and below
        LinearLayout rest = new LinearLayout(c);
        rest.setOrientation(LinearLayout.VERTICAL);
        rest.setBackgroundResource(R.drawable.bg_card);
        int p = Ui.dp(c, 6);
        rest.setPadding(p, p, p, p);
        for (int r = 3; r < order.size(); r++) {
            rest.addView(restRow(order.get(r), r + 1));
        }
        LinearLayout.LayoutParams restLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        restLp.topMargin = Ui.dp(c, 12);
        board.addView(rest, restLp);

        // 提示：還差多少超越前一名 / Tip: how much more to pass the next person
        int me = order.indexOf(3);
        String tip;
        if (me == 0) {
            tip = "你是好友圈第 1 名，繼續保持！";
        } else {
            int ahead = order.get(me - 1);
            double gap = VALUES[ahead][metric] - VALUES[3][metric] + (metric == 0 ? 1 : 0.1);
            tip = "你排第 " + (me + 1) + " 名，再 " + format(gap) + " 就能超越" + DemoData.FRIENDS[ahead] + "。";
        }
        TextView tipView = text(tip, 13, false, R.color.status_verified_text);
        tipView.setId(R.id.text_leader_tip);
        tipView.setBackgroundResource(R.drawable.bg_note_verified);
        int tp = Ui.dp(c, 12);
        tipView.setPadding(tp, tp, tp, tp);
        LinearLayout.LayoutParams tipLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tipLp.topMargin = Ui.dp(c, 12);
        board.addView(tipView, tipLp);
    }

    private String format(double v) {
        return metric == 0 ? String.valueOf((int) Math.round(v)) + " 個"
                : String.format(Locale.US, "%.1f km", v);
    }

    private View podiumColumn(int friend, int rank) {
        Context c = requireContext();
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        String name = DemoData.FRIENDS[friend];
        TextView avatar = Ui.avatar(c, name, DemoData.avatarColor(name), rank == 0 ? 64 : 52, RINGS[rank]);
        col.addView(avatar);
        TextView n = text(name, 14, true, R.color.text_primary);
        n.setGravity(Gravity.CENTER_HORIZONTAL);
        n.setPadding(0, Ui.dp(c, 6), 0, 0);
        col.addView(n);
        TextView v = text(format(VALUES[friend][metric]), 13, false, R.color.text_primary);
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        col.addView(v);
        TextView block = text(String.valueOf(rank + 1), 20, true, R.color.text_on_dark);
        block.setGravity(Gravity.CENTER_HORIZONTAL);
        block.setPadding(0, Ui.dp(c, 8), 0, 0);
        float r = Ui.dp(c, 10);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(BLOCKS[rank]);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        block.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, BLOCK_HEIGHTS[rank]));
        lp.topMargin = Ui.dp(c, 6);
        col.addView(block, lp);
        col.setContentDescription("第 " + (rank + 1) + " 名 " + name + " " + format(VALUES[friend][metric]));
        return col;
    }

    // 自己那一列淡綠底加粗 / The current user's row is light green and bold
    private View restRow(int friend, int rank) {
        Context c = requireContext();
        String name = DemoData.FRIENDS[friend];
        boolean me = "我".equals(name);
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int p = Ui.dp(c, 8);
        row.setPadding(p, p, p, p);
        if (me) {
            row.setBackground(Ui.rounded(Ui.color(c, R.color.sage), Ui.dp(c, 10)));
        }
        TextView r = text(String.valueOf(rank), 15, true, R.color.text_secondary);
        row.addView(r, new LinearLayout.LayoutParams(Ui.dp(c, 26), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(Ui.avatar(c, name, DemoData.avatarColor(name), 36, 0));
        TextView n = text(name, 15, me, R.color.text_primary);
        n.setPadding(Ui.dp(c, 12), 0, 0, 0);
        row.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text(format(VALUES[friend][metric]), 15, true, R.color.text_primary));
        return row;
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
