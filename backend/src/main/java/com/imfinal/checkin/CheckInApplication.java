package com.imfinal.checkin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 打卡模組後端程式進入點。
 * Entry point of the check-in module backend.
 */
@SpringBootApplication
public class CheckInApplication {
    public static void main(String[] args) {
        SpringApplication.run(CheckInApplication.class, args);
    }
}
