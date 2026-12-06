package com.sportmap.common;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康檢查：確認後端有在跑 / Health check: confirms the backend is running.
 * 用瀏覽器打開 http://localhost:8080/api/health 會看到 {"status":"ok"}。
 */
@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
