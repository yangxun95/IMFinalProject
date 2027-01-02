package com.sportmap.gamification;

/**
 * 解鎖條件要數什麼。每種都先套用 Rule 的篩選（運動、地區、月份、海拔、時段），再數符合的打卡。
 * What an unlock condition counts. Every type first applies the Rule's filters
 * (sport, region, months, elevation, hours), then counts the matching check-ins.
 */
public enum RuleType {
    CHECKINS("次"),           // 打卡次數 / number of check-ins
    PLACES("個地點"),          // 不同地點數 / distinct places
    BAIYUE("座百岳"),          // 不同百岳數 / distinct 100-peaks summits
    COUNTIES("個縣市"),        // 不同縣市數 / distinct counties
    SPORTS("種運動"),          // 玩過幾種運動 / distinct sports
    SPORTS_EACH("次"),        // 四種運動「各」幾次（取最少的那種）/ check-ins of EACH sport (the lowest of the four)
    EAST_WEST("個地點"),       // 東部、西部「各」點亮幾個地點（取少的那邊）/ distinct places on EACH of the east and west sides (the lower)
    DISTANCE_KM("km"),       // 累積公里 / total km
    CLIMB_M("m");            // 累積爬升公尺 / total climb in meters

    private final String unit;

    RuleType(String unit) {
        this.unit = unit;
    }

    /** 進度的單位，畫面用來寫「還差 1 個地點」/ Unit of the progress, for texts such as "1 more place" */
    public String unit() {
        return unit;
    }
}
