package com.sportmap.gamification;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.sportmap.place.Place;
import com.sportmap.place.SportType;
import com.sportmap.stats.CheckinRecord;

/**
 * 算出一個條件目前的進度，以及在哪一次打卡達成。純計算，不碰資料庫。
 * Works out a condition's progress and which check-in completed it. Pure calculation, no database.
 */
public final class RuleEvaluator {

    private RuleEvaluator() {
    }

    /**
     * 進度 / Progress.
     *
     * @param current   目前數字（最多到 target）/ current number, capped at target
     * @param target    目標 / target
     * @param reachedAt 達成那次打卡的時間，還沒達成是 null / time of the completing check-in, null if not reached
     */
    public record Progress(int current, int target, LocalDateTime reachedAt) {
        public boolean reached() {
            return reachedAt != null;
        }
    }

    /**
     * checkins 要由舊到新排好。verifiedOnly＝只算已驗證的打卡（稀有以上的徽章）。
     * checkins must be oldest first. verifiedOnly = count verified check-ins only (rare badges and above).
     */
    public static Progress evaluate(Rule rule, boolean verifiedOnly, List<CheckinRecord> checkins) {
        int target = Math.max(1, rule.getTarget());
        Set<Object> distinct = new HashSet<>();
        Set<Long> east = new HashSet<>();
        Set<Long> west = new HashSet<>();
        Map<SportType, Integer> perSport = new EnumMap<>(SportType.class);
        double sum = 0;
        double value = 0;
        LocalDateTime reachedAt = null;
        for (CheckinRecord c : checkins) {
            if ((verifiedOnly && !c.verified()) || !matches(rule, c)) {
                continue;
            }
            switch (rule.getRuleType()) {
                case CHECKINS -> value++;
                case PLACES -> {
                    distinct.add(c.placeId());
                    value = distinct.size();
                }
                case BAIYUE -> {
                    if (c.baiyueRank() != null) {
                        distinct.add(c.baiyueRank());
                    }
                    value = distinct.size();
                }
                case COUNTIES -> {
                    distinct.add(Counties.normalize(c.county()));
                    value = distinct.size();
                }
                case SPORTS -> {
                    distinct.add(c.sport());
                    value = distinct.size();
                }
                case SPORTS_EACH -> {
                    perSport.merge(c.sport(), 1, Integer::sum);
                    int min = Integer.MAX_VALUE;
                    for (SportType s : SportType.values()) {
                        min = Math.min(min, perSport.getOrDefault(s, 0));
                    }
                    value = min;
                }
                case EAST_WEST -> {
                    String side = Counties.side(c.county());
                    if ("EAST".equals(side)) {
                        east.add(c.placeId());
                    } else if ("WEST".equals(side)) {
                        west.add(c.placeId());
                    }
                    value = Math.min(east.size(), west.size());
                }
                case DISTANCE_KM -> {
                    sum += c.distanceKm();
                    value = sum;
                }
                case CLIMB_M -> {
                    sum += c.climbM();
                    value = sum;
                }
            }
            if (reachedAt == null && value >= target) {
                reachedAt = c.checkedInAt();
            }
        }
        return new Progress((int) Math.min(target, Math.floor(value)), target, reachedAt);
    }

    /**
     * 條件是不是任何地點都算，例如只看時間或次數的「夜行者」。
     * Whether any place counts, e.g. 夜行者, which only looks at the time and the number of check-ins.
     */
    static boolean anyPlace(Rule rule) {
        return rule.getSport() == null && rule.getRegion() == null && rule.getMinElevation() == null
                && rule.getRuleType() != RuleType.BAIYUE;
    }

    /**
     * 這個地點和條件有沒有關係：只看運動、地區、海拔、百岳，不看月份和時段（徽章地圖用）。
     * Whether a place is related to the rule: sport, region, elevation and 100-peaks only, not months or hours
     * (used by the badge map).
     */
    static boolean placeMatches(Rule rule, Place p) {
        return passesPlaceFilters(rule, p.getSportType(), p.getCounty(), p.getElevationM())
                && (rule.getRuleType() != RuleType.BAIYUE || p.getBaiyueRank() != null);
    }

    // 條件裡和地點有關的篩選，打卡和徽章地圖共用，兩邊才不會不一樣
    // The rule's place filters, shared by check-ins and the badge map so the two cannot drift apart
    private static boolean passesPlaceFilters(Rule rule, SportType sport, String county, Integer elevationM) {
        if (rule.getSport() != null && rule.getSport() != sport) {
            return false;
        }
        if (rule.getRegion() != null && !rule.getRegion().equals(Counties.region(county))) {
            return false;
        }
        return rule.getMinElevation() == null || (elevationM != null && elevationM >= rule.getMinElevation());
    }

    /** 這次打卡符不符合條件的篩選 / Whether a check-in passes the rule's filters */
    static boolean matches(Rule rule, CheckinRecord c) {
        if (!passesPlaceFilters(rule, c.sport(), c.county(), c.elevationM())) {
            return false;
        }
        if (rule.getMonths() != null && !rule.getMonths().isBlank()) {
            boolean found = false;
            for (String m : rule.getMonths().split(",")) {
                if (Integer.parseInt(m.trim()) == c.checkedInAt().getMonthValue()) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        if (rule.getHourFrom() != null && rule.getHourTo() != null) {
            int h = c.checkedInAt().getHour();
            int from = rule.getHourFrom();
            int to = rule.getHourTo();
            boolean inside = from <= to ? (h >= from && h < to) : (h >= from || h < to);
            if (!inside) {
                return false;
            }
        }
        return true;
    }
}
