package com.sportmap.app.boss;

import com.sportmap.app.game.Game;

/**
 * 每種動物自己的招式：擦到、打中、完美各一招。只影響名稱和動作，傷害規則都一樣，所以養哪種動物都公平。
 * Each animal's own moves: one for a graze, a hit and a perfect hit. Names and motions only; the damage rules are
 * the same for all, so every animal is fair.
 */
final class Moves {

    private Moves() {
    }

    static String name(String species, Game.Hit h) {
        String[] moves = of(species);
        return moves[h.perfect ? 2 : h.good ? 1 : 0];
    }

    /** 擦到、打中、完美 / Graze, hit, perfect */
    static String[] of(String species) {
        switch (species) {
            case "WATER": return new String[]{"水花輕濺", "龜殼衝撞", "大海迴旋"};
            case "RUN": return new String[]{"貓貓拳", "利爪連擊", "草叢飛撲"};
            case "BIKE": return new String[]{"羽毛飄落", "長尾橫掃", "高空俯衝"};
            default: return new String[]{"熊掌輕拍", "黑熊重拳", "月光 V 字斬"};     // 黑熊胸前的白色 V / The white V on its chest
        }
    }
}
