package com.sportmap.app.game;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.sportmap.app.common.ui.Ui;

/**
 * 「冒險」裡每一頁的父類別：一個可以捲動的直欄，資料變了就呼叫 render() 重畫。
 * Base for each page of the adventure tab: a scrolling column that is redrawn with render() when data changes.
 */
public abstract class GamePage extends Fragment {

    protected LinearLayout page;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle saved) {
        Context c = requireContext();
        ScrollView scroll = new ScrollView(c);
        page = new LinearLayout(c);
        page.setOrientation(LinearLayout.VERTICAL);
        int side = Ui.dp(c, 20);
        page.setPadding(side, Ui.dp(c, 4), side, Ui.dp(c, 20));
        scroll.addView(page);
        return scroll;
    }

    // 每次顯示都重畫，打卡回來才會是新的 / Redraw every time it shows, so it is fresh after a check-in
    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    protected Game game() {
        return Game.get(requireContext());
    }

    protected abstract void render();

    /** 切到「冒險」的另一頁 / Switches to another page of the adventure tab */
    protected void openPage(int section) {
        if (getParentFragment() instanceof AdventureFragment) {
            ((AdventureFragment) getParentFragment()).open(section);
        }
    }
}
