package com.imfinal.checkin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API 層測試：確認 HTTP 狀態碼與 JSON 格式。
 * API-level tests: HTTP status codes and JSON shape.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CheckInControllerTest {

    @Autowired MockMvc mvc;

    @Test
    void manualCheckInReturns201() throws Exception {
        mvc.perform(post("/api/checkins/manual")
                        .header("X-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locationId\":2,\"activityTime\":\"2025-01-01T00:00:00Z\",\"note\":\"夜景很美\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("MANUAL"))
                .andExpect(jsonPath("$.verified").value(false));
    }

    @Test
    void gpsTooFarReturns422WithCode() throws Exception {
        // 人在台北車站，卻想打卡玉山 / Standing at Taipei Main Station, trying to check in at Yushan
        mvc.perform(post("/api/checkins/gps")
                        .header("X-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locationId\":1,\"latitude\":25.0478,\"longitude\":121.5170,\"accuracyMeters\":8}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("TOO_FAR"));
    }

    @Test
    void missingFieldReturns400() throws Exception {
        mvc.perform(post("/api/checkins/gps")
                        .header("X-User-Id", "3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locationId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void missingUserHeaderReturns401() throws Exception {
        mvc.perform(get("/api/checkins")).andExpect(status().isUnauthorized());
    }
}
