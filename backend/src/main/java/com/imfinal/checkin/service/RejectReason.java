package com.imfinal.checkin.service;

/**
 * 打卡被拒絕的原因代碼，前端可依代碼顯示不同提示。
 * Rejection reason codes; the app can show a different message for each.
 */
public enum RejectReason {
    MOCK_LOCATION,      // 偵測到模擬定位 / Mock location detected
    LOW_ACCURACY,       // GPS 精度太差 / GPS accuracy too low
    STALE_TIMESTAMP,    // 定位時間與伺服器差太多（疑似重送舊資料） / Timestamp too far from server time (possible replay)
    TOO_FAR,            // 不在地點範圍內 / Outside the location radius
    COOLDOWN,           // 冷卻時間內重複打卡 / Repeated check-in within cooldown
    IMPOSSIBLE_TRAVEL,  // 與上一筆打卡距離/時間不合理 / Implausible travel from the previous check-in
    FUTURE_TIME,        // 手動打卡時間在未來 / Manual check-in time is in the future
    DUPLICATE_MANUAL    // 同一天同地點已手動打卡 / Same location already manually checked in that day
}
