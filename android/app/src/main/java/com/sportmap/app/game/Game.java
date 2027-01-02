package com.sportmap.app.game;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.function.Consumer;

/**
 * 遊戲的共用接口。六份的畫面都只認識這個類別，所以不用互相等：
 * 現在用存在手機上的 {@link LocalGame}，等大家的後端都好了，組長再把 get() 換成連後端的版本，畫面不用改。
 *
 * The shared contract of the game. Every share's screen knows only this class, so nobody waits for anybody:
 * today it is the on-phone {@link LocalGame}; once all backends are ready the team lead switches get() to a
 * backend version and the screens stay the same.
 *
 * 每個動作做完才呼叫 done（一定在主執行緒）。/ Each action calls done when finished, always on the main thread.
 */
public abstract class Game {

    /** 一次打卡換到的東西 / What one check-in earned */
    public static class Reward {
        public int food;
        public int attacks;
        public boolean weakSport;       // 剛好是魔王怕的運動 / The boss is weak to this sport
        public boolean eggCracked;      // 蛋又裂開一點 / The egg cracked a little more
        public boolean hatched;         // 這次打卡孵出來了 / This check-in hatched the egg
        public boolean dailyLimit;      // 今天的獎勵已經領滿 / Today's rewards are used up
    }

    /** 一次出招的結果 / The result of one attack */
    public static class Hit {
        public int damage;
        public boolean perfect;
        public boolean good;
        public boolean weak;            // 弱點攻擊 1.5 倍 / Weakness hit, 1.5 times the damage
        public boolean defeated;        // 這一招打倒了魔王 / This attack defeated the boss
    }

    public static Game get(@NonNull Context context) {
        return new LocalGame(context);
    }

    /** 現在的狀態（不會是 null）/ The current state, never null */
    @NonNull
    public abstract GameState state();

    /**
     * 第 3 份：打卡成功後呼叫。同一筆打卡（checkInId）只給一次獎勵。
     * Share 3: called after a successful check-in. Each check-in (checkInId) is rewarded once.
     */
    public abstract void checkedIn(long checkInId, String sport, boolean verified, Consumer<Reward> done);

    // ===== 第 1 份：夥伴 / Share 1: companion =====
    public abstract void rename(String name, Runnable done);

    /** 餵一份飼料；進化時給 true / Feeds once; passes true when it evolves */
    public abstract void feed(Consumer<Boolean> done);

    public abstract void pet(Runnable done);

    // ===== 第 2 份：魔王 / Share 2: boss =====
    /** offset：指針離正中央多遠，0 是正中央、0.5 是最邊邊 / How far the needle is from the centre: 0 centre, 0.5 edge */
    public abstract void attack(double offset, Consumer<Hit> done);

    // ===== 第 4 份：寶箱與裝備 / Share 4: chests and gear =====
    /** 開一個寶箱；給裝備代碼，裝備都有了就給 null（改送飼料）/ Opens a chest: a gear code, or null for food when all are owned */
    public abstract void openChest(Consumer<String> done);

    public abstract void wear(String gear, boolean on, Runnable done);

    // ===== 第 5 份：小隊 / Share 5: squad =====
    public abstract void invite(String friend, Runnable done);

    // ===== 示範工具：排練和展示用 / Demo tools for rehearsals and the demo =====
    /** 準備展示：蛋差一次打卡就孵出來，魔王剩一點血 / One check-in from hatching, and a boss low on health */
    public abstract void prepareDemo();

    public abstract void nextWeek();

    public abstract void restart();

    /** 模擬一次打卡，不受每天上限限制 / Simulates a check-in, ignoring the daily limit */
    public abstract void simulateCheckIn(String sport, Consumer<Reward> done);

    @Nullable
    public static String gearName(@Nullable String gear) {
        if (gear == null) {
            return null;
        }
        switch (gear) {
            case "hat": return "登山帽";
            case "scarf": return "紅圍巾";
            case "glass": return "墨鏡";
            default: return gear;
        }
    }
}
