package com.imfinal.checkin.service;

/**
 * 打卡未通過驗證時拋出。
 * Thrown when a check-in fails validation.
 */
public class CheckInRejectedException extends RuntimeException {

    private final RejectReason reason;

    public CheckInRejectedException(RejectReason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public RejectReason getReason() {
        return reason;
    }
}
