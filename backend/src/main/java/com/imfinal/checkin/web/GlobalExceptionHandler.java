package com.imfinal.checkin.web;

import com.imfinal.checkin.service.CheckInRejectedException;
import com.imfinal.checkin.service.NotFoundException;
import com.imfinal.checkin.web.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 統一把例外轉成 JSON 錯誤格式。
 * Turns exceptions into a uniform JSON error body.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 打卡驗證失敗 → 422 / Check-in rejected → 422 */
    @ExceptionHandler(CheckInRejectedException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ErrorResponse rejected(CheckInRejectedException e) {
        return new ErrorResponse(e.getReason().name(), e.getMessage());
    }

    /** 資源不存在 → 404 / Not found → 404 */
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse notFound(NotFoundException e) {
        return new ErrorResponse("NOT_FOUND", e.getMessage());
    }

    /** 欄位格式錯誤 → 400 / Invalid fields → 400 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse invalid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .findFirst().orElse("invalid request");
        return new ErrorResponse("INVALID_REQUEST", msg);
    }

    /** 缺少使用者標頭 → 401 / Missing user header → 401 */
    @ExceptionHandler(MissingRequestHeaderException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse noUser(MissingRequestHeaderException e) {
        return new ErrorResponse("UNAUTHORIZED", "缺少 X-User-Id / Missing X-User-Id header");
    }
}
