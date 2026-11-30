import java.util.ArrayList;
import java.util.List;

/**
 * 打卡功能練習版：#9 手動打卡、#8 GPS 打卡
 * Check-in practice version: #9 manual check-in, #8 GPS check-in
 *
 * 只有這一個檔案，按「執行」就會跑出結果。
 * Just this one file. Press "Run" to see the results.
 */
public class Main {

    // =========================================================
    // 第 1 步：地點 Step 1: A location
    // 一個地點有：名字、緯度、經度、打卡半徑（公尺）
    // A location has: name, latitude, longitude, check-in radius (meters)
    // =========================================================
    static class Location {
        String name;
        double lat;     // 緯度 latitude
        double lng;     // 經度 longitude
        int radius;     // 打卡半徑（公尺） check-in radius (m)

        Location(String name, double lat, double lng, int radius) {
            this.name = name;
            this.lat = lat;
            this.lng = lng;
            this.radius = radius;
        }
    }

    // =========================================================
    // 第 2 步：打卡紀錄 Step 2: A check-in record
    // 記下去了哪裡、用什麼方式打卡、有沒有驗證
    // Records where, how (MANUAL / GPS), and whether it is verified
    // =========================================================
    static class CheckIn {
        Location location;
        String type;       // "MANUAL" 手動 或 or "GPS"
        boolean verified;  // 是否已驗證 verified or not

        CheckIn(Location location, String type, boolean verified) {
            this.location = location;
            this.type = type;
            this.verified = verified;
        }
    }

    // 所有打卡紀錄（先存在記憶體，之後才換成資料庫）
    // All check-ins (kept in memory for now; a database comes later)
    static List<CheckIn> records = new ArrayList<>();

    // =========================================================
    // 第 3 步：計算兩點距離（Haversine 公式）
    // Step 3: Distance between two points (Haversine formula)
    // 輸入兩組經緯度，回傳相距幾公尺
    // Input two lat/lng pairs, returns the distance in meters
    // =========================================================
    static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double R = 6371000; // 地球半徑（公尺） Earth radius (m)
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    // =========================================================
    // 第 4 步：#9 手動打卡 Step 4: #9 Manual check-in
    // 使用者自己選地點，不檢查位置，所以標記為「未驗證」
    // The user picks the place; no location check, so it is "unverified"
    // =========================================================
    static void manualCheckIn(Location place) {
        records.add(new CheckIn(place, "MANUAL", false));
        System.out.println("[成功] 手動打卡成功 Manual OK：" + place.name + "（未驗證 unverified）");
    }

    // =========================================================
    // 第 5 步：#8 GPS 打卡 Step 5: #8 GPS check-in
    // 檢查兩件事：(1) GPS 夠不夠準 (2) 人是不是在地點範圍內
    // Two checks: (1) is GPS accurate enough (2) is the user inside the radius
    // =========================================================
    static void gpsCheckIn(Location place, double userLat, double userLng, double accuracy) {

        // 檢查 1：GPS 誤差超過 100 公尺就不准
        // Check 1: reject if GPS error is over 100 m
        if (accuracy > 100) {
            System.out.println("[失敗] GPS 打卡失敗 GPS failed：訊號太差 signal too weak（誤差 error "
                    + accuracy + " m）");
            return; // 結束，不存紀錄 stop, nothing saved
        }

        // 檢查 2：算出使用者離地點多遠
        // Check 2: how far the user is from the place
        double distance = distanceMeters(userLat, userLng, place.lat, place.lng);

        if (distance > place.radius) {
            System.out.printf("[失敗] GPS 打卡失敗 GPS failed：離%s還有 %.0f 公尺 (%.0f m away, need <= %d m)%n",
                    place.name, distance, distance, place.radius);
            return;
        }

        // 兩個檢查都通過 → 存成「已驗證」
        // Both checks passed → save as "verified"
        records.add(new CheckIn(place, "GPS", true));
        System.out.printf("[成功] GPS 打卡成功 GPS OK：%s（距離 distance %.0f m，已驗證 verified）%n",
                place.name, distance);
    }

    // =========================================================
    // 第 6 步：主程式，模擬幾種情況來測試
    // Step 6: Main program, simulate several cases to test
    // =========================================================
    public static void main(String[] args) {

        // 建立兩個地點（座標為近似值） Two sample places (approximate coordinates)
        Location yushan = new Location("玉山主峰 Yushan", 23.4700, 120.9573, 50);
        Location xiangshan = new Location("象山步道 Elephant Mtn", 25.0272, 121.5707, 150);

        System.out.println("===== 測試 #9 手動打卡 Test manual =====");
        manualCheckIn(xiangshan);

        System.out.println();
        System.out.println("===== 測試 #8 GPS 打卡 Test GPS =====");

        // 情況 A：人在玉山山頂旁邊（約 20 公尺）→ 應該成功
        // Case A: standing ~20 m from the summit → should pass
        gpsCheckIn(yushan, 23.47018, 120.9573, 10);

        // 情況 B：人在台北車站，卻想打卡玉山 → 應該失敗（太遠）
        // Case B: at Taipei Main Station, trying Yushan → should fail (too far)
        gpsCheckIn(yushan, 25.0478, 121.5170, 10);

        // 情況 C：人在山頂但 GPS 誤差 250 公尺 → 應該失敗（訊號差）
        // Case C: on the summit but GPS error is 250 m → should fail (weak signal)
        gpsCheckIn(yushan, 23.4700, 120.9573, 250);

        // 印出所有成功的紀錄 Print all saved records
        System.out.println();
        System.out.println("===== 我的打卡紀錄 My records =====");
        for (CheckIn c : records) {
            System.out.println("- " + c.location.name + " | " + c.type
                    + " | " + (c.verified ? "已驗證 verified" : "未驗證 unverified"));
        }
    }
}
