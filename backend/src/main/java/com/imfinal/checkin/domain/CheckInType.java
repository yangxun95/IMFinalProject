package com.imfinal.checkin.domain;

/**
 * 打卡方式。
 * How the check-in was made.
 */
public enum CheckInType {
    /** 手動打卡（#9）：使用者自行選擇地點，未經 GPS 驗證。 / Manual (#9): user-picked, not GPS-verified. */
    MANUAL,
    /** GPS 打卡（#8）：伺服器驗證使用者確實在現場。 / GPS (#8): server verified the user is on site. */
    GPS
}
