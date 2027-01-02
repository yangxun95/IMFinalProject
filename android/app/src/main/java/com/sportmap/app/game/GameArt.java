package com.sportmap.app.game;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;

import androidx.appcompat.content.res.AppCompatResources;

import com.sportmap.app.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 遊戲的圖：動物、裝備、蛋、魔王 / The game's pictures: animals, gear, eggs and bosses */
public final class GameArt {

    private GameArt() {
    }

    public static String speciesName(String sport) {
        switch (sport) {
            case "WATER": return "綠蠵龜";
            case "RUN": return "石虎";
            case "BIKE": return "台灣藍鵲";
            default: return "台灣黑熊";
        }
    }

    public static String stageName(int stage) {
        return stage == 3 ? "傳說" : stage == 2 ? "長大了" : "寶寶";
    }

    /** 動物加上身上的裝備；joy 是瞇眼笑 / The animal with its gear; joy shows smiling eyes */
    public static Drawable pal(Context c, String sport, int stage, List<String> worn, boolean joy) {
        List<Drawable> layers = new ArrayList<>();
        if (stage == 3) {
            layers.add(AppCompatResources.getDrawable(c, R.drawable.game_halo));
        }
        layers.add(AppCompatResources.getDrawable(c, body(sport, joy)));
        // 固定順序，帽子才會在最上面 / Fixed order so the hat stays on top
        for (String gear : new String[]{"scarf", "glass", "hat"}) {
            if (worn.contains(gear)) {
                layers.add(AppCompatResources.getDrawable(c, gear(gear)));
            }
        }
        return new LayerDrawable(layers.toArray(new Drawable[0]));
    }

    /** 圖鑑裡的小圖 / The small picture in the animal book */
    public static Drawable portrait(Context c, String sport) {
        return pal(c, sport, 2, Collections.emptyList(), false);
    }

    private static int body(String sport, boolean joy) {
        switch (sport) {
            case "WATER": return joy ? R.drawable.game_pal_water_joy : R.drawable.game_pal_water;
            case "RUN": return joy ? R.drawable.game_pal_run_joy : R.drawable.game_pal_run;
            case "BIKE": return joy ? R.drawable.game_pal_bike_joy : R.drawable.game_pal_bike;
            default: return joy ? R.drawable.game_pal_hike_joy : R.drawable.game_pal_hike;
        }
    }

    public static int gear(String gear) {
        return "hat".equals(gear) ? R.drawable.game_gear_hat
                : "scarf".equals(gear) ? R.drawable.game_gear_scarf : R.drawable.game_gear_glass;
    }

    public static int egg(int cracks) {
        return cracks >= 2 ? R.drawable.game_egg_2 : cracks == 1 ? R.drawable.game_egg_1 : R.drawable.game_egg_0;
    }

    /** 血量剩三成以下會生氣 / The boss gets angry below 30% health */
    public static int boss(GameState s) {
        boolean angry = s.bossHp() < s.boss().maxHp * 0.3;
        if ("QUILT".equals(s.boss().code)) {
            return angry ? R.drawable.game_boss_quilt_angry : R.drawable.game_boss_quilt;
        }
        return angry ? R.drawable.game_boss_sofa_angry : R.drawable.game_boss_sofa;
    }
}
