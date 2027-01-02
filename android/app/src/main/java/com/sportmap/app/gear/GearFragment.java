package com.sportmap.app.gear;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.game.Game;
import com.sportmap.app.game.GameArt;
import com.sportmap.app.game.GamePage;
import com.sportmap.app.game.GameState;
import com.sportmap.app.game.GameUi;
import com.sportmap.app.game.LocalGame;

/** 第 4 份「裝備」：看拿到哪些，點一下穿上或脫下 / Share 4, gear: see what you own and tap to put it on or take it off */
public class GearFragment extends GamePage {

    @Override
    protected void render() {
        Context c = requireContext();
        GameState s = game().state();
        page.removeAllViews();

        FrameLayout stage = GameUi.stage(c, R.drawable.game_bg_hills);
        ImageView pal = new ImageView(c);
        if (s.hatched()) {
            pal.setImageDrawable(GameArt.pal(c, s.species, s.stage(), s.wornGear, false));
        } else {
            pal.setImageResource(GameArt.egg(s.egg.size()));
        }
        pal.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.dp(c, 200), Ui.dp(c, 200), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = Ui.dp(c, 8);
        stage.addView(pal, lp);
        page.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 250)));
        page.addView(GameUi.text(c, "打倒魔王開寶箱拿裝備，點一下穿上或脫下。", 13, false, R.color.text_secondary), GameUi.below(c, 12));

        if (s.chests > 0) {
            MaterialButton open = GameUi.primary(c, "打開寶箱（" + s.chests + "）");
            open.setId(R.id.btn_open_chest);
            open.setOnClickListener(v -> ChestDialog.show(c, this::render));
            page.addView(open, GameUi.below(c, 12));
        }

        LinearLayout row = new LinearLayout(c);
        row.setId(R.id.row_gear);
        for (String gear : LocalGame.GEAR) {
            LinearLayout.LayoutParams cell = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            cell.leftMargin = row.getChildCount() > 0 ? Ui.dp(c, 10) : 0;
            row.addView(item(c, s, gear), cell);
        }
        page.addView(row, GameUi.below(c, 12));
    }

    private View item(Context c, GameState s, String gear) {
        boolean owned = s.ownedGear.contains(gear);
        boolean worn = s.wornGear.contains(gear);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(c, 10);
        box.setPadding(pad, pad, pad, pad);
        box.setBackgroundResource(R.drawable.bg_card);
        if (worn) {
            Ui.tintBackground(box, R.color.sage);
        }
        ImageView art = new ImageView(c);
        art.setImageResource(GameArt.gear(gear));
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        art.setAlpha(owned ? 1f : 0.25f);
        box.addView(art, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 96)));
        for (String line : new String[]{Game.gearName(gear), !owned ? "還沒拿到" : worn ? "穿著" : "收起來了"}) {
            boolean title = box.getChildCount() == 1;
            TextView t = GameUi.text(c, line, title ? 15 : 12, title, title ? R.color.text_primary : R.color.text_secondary);
            t.setGravity(Gravity.CENTER_HORIZONTAL);
            box.addView(t);
        }
        if (owned) {
            box.setOnClickListener(v -> game().wear(gear, !worn, this::render));
        }
        return box;
    }
}
