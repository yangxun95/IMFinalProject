package com.imfinal.checkin.web.dto;

/**
 * 錯誤回應格式。
 * Error response body.
 *
 * @param code    錯誤代碼（如 TOO_FAR） / Error code (e.g. TOO_FAR)
 * @param message 給使用者看的訊息 / Human-readable message
 */
public record ErrorResponse(String code, String message) {
}
