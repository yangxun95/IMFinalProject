package com.sportmap.app.gear;

import android.content.Context;

import androidx.appcompat.content.res.AppCompatResources;

import com.sportmap.app.R;
import com.sportmap.app.game.Game;
import com.sportmap.app.game.GameArt;
import com.sportmap.app.game.GameState;
import com.sportmap.app.game.GameUi;
import com.sportmap.app.game.LocalGame;

/** 第 4 份「寶箱」：先看到寶箱，打開後看到夥伴穿上新裝備 / Share 4, chests: the chest, then the companion in its new gear */
public final class ChestDialog {

    private ChestDialog() {
    }

    public static void show(Context c, Runnable after) {
        String boss = Game.get(c).state().boss().name;
        GameUi.dialog(c, AppCompatResources.getDrawable(c, R.drawable.game_chest), "打倒" + boss + "了",
                "小隊每個人都有一個寶箱。", null, "打開寶箱", () -> Game.get(c).openChest(gear -> {
                    after.run();
                    GameState s = Game.get(c).state();
                    GameUi.dialog(c, GameArt.pal(c, s.species, s.stage(), s.wornGear, true),
                            gear != null ? "拿到" + Game.gearName(gear) : "拿到 " + LocalGame.FOOD_INSTEAD_OF_GEAR + " 份飼料",
                            gear != null ? s.palName + "已經穿上了。" : "裝備都收集完了，改送飼料。", null, "收下", () -> { });
                }));
    }
}
