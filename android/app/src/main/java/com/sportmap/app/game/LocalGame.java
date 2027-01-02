package com.sportmap.app.game;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sportmap.app.common.network.Session;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 存在手機上的遊戲（示範資料版）：規則是真的，打卡獎勵來自真的打卡，只是進度還沒存到後端，隊友也是示範的。
 * 每個帳號各存一份。各份做後端時，數字和規則照這裡抄，結果才會一樣。
 *
 * The on-phone game (sample-data version): the rules are real and rewards come from real check-ins; only the progress
 * is not on the backend yet and the squad mates are samples. Each account has its own save. When building the
 * backends, copy the numbers and rules from here so the results match.
 */
public class LocalGame extends Game {

    public static final int FOOD_VERIFIED = 3;
    public static final int FOOD_BACKFILL = 1;
    public static final int ATTACKS_VERIFIED = 3;
    public static final int MAX_CHECK_INS_PER_DAY = 2;  // 不鼓勵硬撐 / Do not push people to overdo it
    public static final int XP_PER_FOOD = 20;
    public static final int MOOD_LOSS_PER_DAY = 5;
    public static final int MIN_MOOD = 30;
    public static final int FOOD_INSTEAD_OF_GEAR = 5;
    public static final String[] GEAR = {"hat", "scarf", "glass"};

    private static final String PREFS = "sportmap_game";

    // 測試時可以換掉 / Replaced in tests
    static Supplier<LocalDate> today = () -> LocalDate.now(ZoneId.of("Asia/Taipei"));
    static Random random = new Random();

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    LocalGame(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    @NonNull
    @Override
    public GameState state() {
        GameState s = null;
        try {
            s = gson.fromJson(prefs.getString(key(), null), GameState.class);
        } catch (JsonSyntaxException ignored) {
            // 存檔壞掉就重新開始，不要閃退 / A broken save starts over instead of crashing
        }
        if (s == null) {
            s = fresh();
        }
        rollOver(s);
        return s;
    }

    private static String key() {
        return "state_" + Session.userId();
    }

    private void save(GameState s) {
        prefs.edit().putString(key(), gson.toJson(s)).apply();
    }

    private static GameState fresh() {
        GameState s = new GameState();
        s.mates = sampleMates();
        return s;
    }

    // 示範隊友 / Sample squad mates
    private static List<GameState.Mate> sampleMates() {
        List<GameState.Mate> mates = new ArrayList<>();
        mates.add(new GameState.Mate("小美", 230));
        mates.add(new GameState.Mate("阿哲", 190));
        mates.add(new GameState.Mate("大熊", 140));
        return mates;
    }

    // 換日：補一次免費出招、心情慢慢下降；換週：下一隻魔王
    // New day: one free attack again and mood drops a little; new week: the next boss
    private void rollOver(GameState s) {
        LocalDate now = today.get();
        String week = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString();
        if (now.toString().equals(s.day) && week.equals(s.week)) {
            return;
        }
        if (!now.toString().equals(s.day)) {
            if (s.day != null) {
                long days = Math.max(0, ChronoUnit.DAYS.between(LocalDate.parse(s.day), now));
                s.mood = (int) Math.max(Math.min(s.mood, MIN_MOOD), s.mood - days * MOOD_LOSS_PER_DAY);
            }
            s.day = now.toString();
            s.checkInsToday = 0;
            s.attacks.put(GameState.FREE, 1);   // 不累積 / Does not pile up
        }
        if (s.week != null && !week.equals(s.week)) {
            newBoss(s);
        }
        s.week = week;
        save(s);
    }

    // 下一隻魔王：傷害歸零，邀請來的隊友留著 / The next boss: damage starts over, invited mates stay
    private static void newBoss(GameState s) {
        s.bossIndex = (s.bossIndex + 1) % GameState.BOSSES.length;
        s.myDamage = 0;
        List<GameState.Mate> samples = sampleMates();
        for (GameState.Mate m : s.mates) {
            m.damage = 0;
            for (GameState.Mate sample : samples) {
                if (sample.name.equals(m.name)) {
                    m.damage = sample.damage;
                }
            }
        }
    }

    // ===== 打卡獎勵 / Check-in rewards =====

    @Override
    public void checkedIn(long checkInId, String sport, boolean verified, Consumer<Reward> done) {
        GameState s = state();
        Reward r = new Reward();
        if (checkInId > 0 && s.rewardedCheckIns.contains(checkInId)) {
            done.accept(r);
            return;
        }
        if (s.checkInsToday >= MAX_CHECK_INS_PER_DAY) {
            r.dailyLimit = true;
            done.accept(r);
            return;
        }
        s.checkInsToday++;
        if (checkInId > 0) {
            s.rewardedCheckIns.add(checkInId);
        }
        give(s, r, sport, verified);
        save(s);
        done.accept(r);
    }

    @Override
    public void simulateCheckIn(String sport, Consumer<Reward> done) {
        GameState s = state();
        Reward r = new Reward();
        give(s, r, sport, true);
        save(s);
        done.accept(r);
    }

    // 補登只給一點飼料：不能出招，也不會讓蛋裂開 / Backfills only give a little food: no attacks, no egg progress
    private static void give(GameState s, Reward r, String sport, boolean verified) {
        r.food = verified ? FOOD_VERIFIED : FOOD_BACKFILL;
        s.food += r.food;
        if (!verified) {
            return;
        }
        r.attacks = ATTACKS_VERIFIED;
        r.weakSport = s.boss().weakSport.equals(sport);
        s.attacks.merge(sport, ATTACKS_VERIFIED, Integer::sum);
        if (s.hatched()) {
            s.mood = Math.min(100, s.mood + 10);
            return;
        }
        s.egg.add(sport);
        r.eggCracked = true;
        if (s.egg.size() >= GameState.EGG_CHECK_INS) {
            s.species = mostDone(s.egg);
            s.palName = GameArt.speciesName(s.species);
            s.mood = 80;
            r.hatched = true;
        }
    }

    // 最常做的運動；一樣多時看最近一次 / The sport done most; the latest one wins a tie
    static String mostDone(List<String> sports) {
        String best = null;
        int most = 0;
        for (int i = sports.size() - 1; i >= 0; i--) {
            int n = 0;
            for (String other : sports) {
                n += other.equals(sports.get(i)) ? 1 : 0;
            }
            if (n > most) {
                most = n;
                best = sports.get(i);
            }
        }
        return best;
    }

    // ===== 夥伴 / Companion =====

    @Override
    public void rename(String name, Runnable done) {
        GameState s = state();
        if (!name.trim().isEmpty()) {
            s.palName = name.trim();
            save(s);
        }
        done.run();
    }

    @Override
    public void feed(Consumer<Boolean> done) {
        GameState s = state();
        boolean evolved = false;
        if (s.hatched() && s.food > 0) {
            int before = s.stage();
            s.food--;
            s.xp += XP_PER_FOOD;
            s.mood = Math.min(100, s.mood + 8);
            evolved = s.stage() > before;
            save(s);
        }
        done.accept(evolved);
    }

    @Override
    public void pet(Runnable done) {
        GameState s = state();
        s.mood = Math.min(100, s.mood + 3);
        save(s);
        done.run();
    }

    // ===== 魔王 / Boss =====

    @Override
    public void attack(double offset, Consumer<Hit> done) {
        GameState s = state();
        Hit h = new Hit();
        String energy = nextEnergy(s);
        if (!s.hatched() || energy == null || s.bossHp() == 0) {
            done.accept(h);
            return;
        }
        s.attacks.merge(energy, -1, Integer::sum);
        h.perfect = offset < 0.07;
        h.good = offset < 0.2;
        h.weak = energy.equals(s.boss().weakSport);
        h.damage = damage(s.level(), h);
        s.myDamage += h.damage;
        h.defeated = s.bossHp() == 0;
        if (h.defeated) {
            s.chests++;
        }
        save(s);
        done.accept(h);
    }

    static int damage(int level, Hit h) {
        double timing = h.perfect ? 2 : h.good ? 1.4 : 0.7;
        return (int) Math.round((26 + level * 4) * timing * (h.weak ? 1.5 : 1));
    }

    // 先用弱點的出招次數，再用其他的 / Spend attacks the boss is weak to first
    private static String nextEnergy(GameState s) {
        if (s.attacks.getOrDefault(s.boss().weakSport, 0) > 0) {
            return s.boss().weakSport;
        }
        for (String sport : s.attacks.keySet()) {
            if (s.attacks.get(sport) > 0) {
                return sport;
            }
        }
        return null;
    }

    // ===== 寶箱與裝備 / Chests and gear =====

    @Override
    public void openChest(Consumer<String> done) {
        GameState s = state();
        String gear = null;
        if (s.chests > 0) {
            s.chests--;
            List<String> missing = new ArrayList<>();
            for (String g : GEAR) {
                if (!s.ownedGear.contains(g)) {
                    missing.add(g);
                }
            }
            if (missing.isEmpty()) {
                s.food += FOOD_INSTEAD_OF_GEAR;
            } else {
                gear = missing.get(random.nextInt(missing.size()));
                s.ownedGear.add(gear);
                s.wornGear.add(gear);
            }
            save(s);
        }
        done.accept(gear);
    }

    @Override
    public void wear(String gear, boolean on, Runnable done) {
        GameState s = state();
        s.wornGear.remove(gear);
        if (on && s.ownedGear.contains(gear)) {
            s.wornGear.add(gear);
        }
        save(s);
        done.run();
    }

    // ===== 小隊 / Squad =====

    @Override
    public void invite(String friend, Runnable done) {
        GameState s = state();
        boolean already = s.mates.stream().anyMatch(m -> m.name.equals(friend));
        // 小隊上限包含自己 / The squad limit includes yourself
        if (!already && s.mates.size() + 1 < GameState.MAX_SQUAD) {
            s.mates.add(new GameState.Mate(friend, 0));
            save(s);
        }
        done.run();
    }

    // ===== 示範工具 / Demo tools =====

    @Override
    public void prepareDemo() {
        prefs.edit().remove(key()).apply();
        GameState s = state();
        s.egg.add("HIKE");
        s.egg.add("RUN");
        s.food = 3;                 // 加上打卡的 3 份，剛好餵到進化 / With 3 from the check-in, exactly enough to evolve
        s.mates.get(0).damage = 330;
        s.mates.get(1).damage = 300;
        s.mates.get(2).damage = 220;    // 剩 150 滴血，一次打卡的出招就打得倒 / 150 health left: one check-in is enough
        save(s);
    }

    @Override
    public void nextWeek() {
        GameState s = state();
        newBoss(s);
        save(s);
    }

    @Override
    public void restart() {
        prefs.edit().remove(key()).apply();
    }
}
