package com.imfinal.checkin;

import com.imfinal.checkin.service.CheckInProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * 共用設定。Clock 做成 Bean，測試時可以換成固定時間。
 * Shared configuration. Clock is a bean so tests can use a fixed time.
 */
@Configuration
@EnableConfigurationProperties(CheckInProperties.class)
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
