package com.imfinal.checkin.service;

/**
 * 找不到資源（例如地點不存在）時拋出。
 * Thrown when a resource (e.g. a location) does not exist.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
