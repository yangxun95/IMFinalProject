package com.sportmap.app.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 遊戲現在的狀態：夥伴、飼料、出招次數、魔王、裝備、小隊。畫面只讀這個物件，改變一律呼叫 {@link Game}。
 * The game's current state: companion, food, attacks, boss, gear and squad. Screens only read it; changes go through Game.
 *
 * 欄位名稱就是以後後端 GET /api/game 的 JSON 名稱，先不要改（見 docs/WORK_PACKAGES_3.md）。
 * Field names are the JSON names of the future GET /api/game; do not rename them (see docs/WORK_PACKAGES_3.md).
 */
public class GameState {

    public static final int EGG_CHECK_INS = 3;      // 幾次打卡孵出來 / Check-ins needed to hatch
    public static final int XP_PER_LEVEL = 60;
    public static final int ADULT_LEVEL = 3;
    public static final int LEGEND_LEVEL = 6;
    public static final int MAX_SQUAD = 6;
    public static final String FREE = "FREE";       // 每天送的出招，不屬於任何運動 / The daily free attack, tied to no sport

    /** 魔王：名稱、血量、弱點運動 / A boss: name, health and the sport it is weak to */
    public static class Boss {
        public final String code;
        public final String name;
        public final int maxHp;
        public final String weakSport;

        public Boss(String code, String name, int maxHp, String weakSport) {
            this.code = code;
            this.name = name;
            this.maxHp = maxHp;
            this.weakSport = weakSport;
        }
    }

    public static final Boss[] BOSSES = {
            new Boss("SOFA", "沙發大魔王", 1000, "HIKE"),
            new Boss("QUILT", "棉被怪", 1100, "RUN")};

    /** 小隊隊員和這週造成的傷害 / A squad member and the damage dealt this week */
    public static class Mate {
        public String name;
        public int damage;

        public Mate(String name, int damage) {
            this.name = name;
            this.damage = damage;
        }
    }

    // ===== 夥伴（第 1 份）/ Companion (share 1) =====
    public List<String> egg = new ArrayList<>();    // 孵蛋期間的運動 / Sports done while the egg was hatching
    public String species;                          // HIKE、WATER、RUN、BIKE；null 是還沒孵出來 / null until hatched
    public String palName;
    public int xp;
    public int mood = 80;                           // 0～100，不會死掉 / 0-100; the companion never dies

    // ===== 獎勵（第 3 份）/ Rewards (share 3) =====
    public int food;
    public Map<String, Integer> attacks = new HashMap<>();  // 運動 → 剩幾次出招 / Sport to attacks left
    public String day;                              // 上次打開的日期 / Date last opened
    public int checkInsToday;
    public List<Long> rewardedCheckIns = new ArrayList<>(); // 已經領過獎勵的打卡 / Check-ins already rewarded

    // ===== 魔王（第 2 份）/ Boss (share 2) =====
    public String week;                             // 這隻魔王是哪一週的（星期一日期）/ The boss's week (its Monday)
    public int bossIndex;
    public int myDamage;

    // ===== 寶箱與裝備（第 4 份）/ Chests and gear (share 4) =====
    public int chests;
    public List<String> ownedGear = new ArrayList<>();
    public List<String> wornGear = new ArrayList<>();

    // ===== 小隊（第 5 份）/ Squad (share 5) =====
    public List<Mate> mates = new ArrayList<>();

    public boolean hatched() {
        return species != null;
    }

    public int level() {
        return 1 + xp / XP_PER_LEVEL;
    }

    /** 1 寶寶、2 長大、3 傳說 / 1 baby, 2 adult, 3 legend */
    public int stage() {
        return level() >= LEGEND_LEVEL ? 3 : level() >= ADULT_LEVEL ? 2 : 1;
    }

    public Boss boss() {
        return BOSSES[bossIndex % BOSSES.length];
    }

    public int bossHp() {
        int left = boss().maxHp - myDamage;
        for (Mate m : mates) {
            left -= m.damage;
        }
        return Math.max(0, left);
    }

    public int attacksLeft() {
        int n = 0;
        for (int count : attacks.values()) {
            n += count;
        }
        return n;
    }
}
