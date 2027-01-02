package com.sportmap.app.game;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sportmap.app.R;
import com.sportmap.app.boss.BossFragment;
import com.sportmap.app.common.ui.SegmentGroup;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.gamification.AchievementsFragment;
import com.sportmap.app.gear.GearFragment;
import com.sportmap.app.pal.PalFragment;

/**
 * 「冒險」分頁（原本的「成就」）：夥伴、大魔王、裝備、徽章四頁。徽章就是第 4 份原本的成就畫面。
 * The adventure tab (formerly achievements): companion, boss, gear and badges. Badges is share 4's original screen.
 */
public class AdventureFragment extends Fragment {

    public static final int PAL = 0;
    public static final int BOSS = 1;
    public static final int GEAR = 2;
    public static final int BADGES = 3;

    private static final String STATE_SECTION = "section";

    private int section = PAL;
    private SegmentGroup segment;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle saved) {
        Context c = requireContext();
        int side = Ui.dp(c, 20);
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout head = new LinearLayout(c);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(side, Ui.dp(c, 16), side, Ui.dp(c, 8));
        head.addView(GameUi.text(c, "冒險", 24, true, R.color.text_primary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView tools = GameUi.text(c, "示範資料 · 工具", 12, false, R.color.text_secondary);
        tools.setId(R.id.btn_game_tools);
        tools.setGravity(Gravity.CENTER);
        tools.setMinHeight(Ui.dp(c, 44));
        tools.setPadding(Ui.dp(c, 12), 0, Ui.dp(c, 12), 0);
        tools.setOnClickListener(v -> showTools());
        head.addView(tools);
        root.addView(head);

        LinearLayout tabs = new LinearLayout(c);
        tabs.setId(R.id.segment_adventure);
        LinearLayout.LayoutParams lp = GameUi.below(c, 0);
        lp.setMargins(side, 0, side, Ui.dp(c, 8));
        root.addView(tabs, lp);

        FrameLayout box = new FrameLayout(c);
        box.setId(R.id.adventure_container);
        root.addView(box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        if (saved != null) {
            section = saved.getInt(STATE_SECTION);
        }
        segment = new SegmentGroup(tabs, new String[]{"夥伴", "大魔王", "裝備", "徽章"}, section, this::show);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle saved) {
        if (saved == null) {
            show(section);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt(STATE_SECTION, section);
    }

    /** 打開某一頁；分頁還沒建立時先記著 / Opens a page; remembered when the tab is not built yet */
    public void open(int section) {
        this.section = section;
        if (getView() != null) {
            segment.select(section);
            show(section);
        }
    }

    private void show(int position) {
        section = position;
        Fragment child = position == BOSS ? new BossFragment()
                : position == GEAR ? new GearFragment()
                : position == BADGES ? new AchievementsFragment() : new PalFragment();
        getChildFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.tab_in, 0)
                .replace(R.id.adventure_container, child)
                .commit();
    }

    // 示範工具：排練、沒有 GPS 訊號時用 / Demo tools for rehearsals or when there is no GPS signal
    private void showTools() {
        String[] items = {"準備展示：差一次打卡就孵出來", "模擬打卡：登山", "模擬打卡：水上", "模擬打卡：路跑",
                "模擬打卡：自行車", "跳到下週的魔王", "從頭開始"};
        String[] sports = {"HIKE", "WATER", "RUN", "BIKE"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("示範工具")
                .setItems(items, (d, which) -> {
                    Game game = Game.get(requireContext());
                    if (which == 0) {
                        game.prepareDemo();
                        open(PAL);
                    } else if (which <= 4) {
                        game.simulateCheckIn(sports[which - 1], r -> open(r.eggCracked ? PAL : section));
                    } else if (which == 5) {
                        game.nextWeek();
                        open(BOSS);
                    } else {
                        game.restart();
                        open(PAL);
                    }
                })
                .show();
    }
}
