package com.sportmap;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

/**
 * 行程 API 測試（工作包 I）/ Trip API tests (work package I).
 */
@SpringBootTest
@AutoConfigureMockMvc
class TripApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void demoTripsAreSeeded() throws Exception {
        mockMvc.perform(get("/api/trips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title", hasItem("合歡山主峰 雪季二訪")))
                .andExpect(jsonPath("$[*].status", hasItem("DONE")));
    }

    @Test
    void createComputesReturnTimeWithTheAppFormula() throws Exception {
        // 4.4 km、爬升 312 m → 走 163 分＋休息 30 分，05:00 出發 → 08:13 下山
        // 4.4 km and 312 m climb → 163 min walking + 30 min rest; start 05:00 → back 08:13
        String body = """
                {"placeId":1,"title":"合歡山 測試行程","startAt":"2026-12-26T05:00:00",
                 "distanceKm":4.4,"climbM":312,"restMinutes":30,"companions":"小美","gearPacked":3,"gearTotal":8}
                """;
        String json = mockMvc.perform(post("/api/trips").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.returnAt", is("2026-12-26T08:13:00")))
                .andExpect(jsonPath("$.status", is("PLANNED")))
                .andExpect(jsonPath("$.placeName", is("合歡山主峰")))
                .andExpect(jsonPath("$.sportType", is("HIKE")))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(json, "$.id");

        mockMvc.perform(get("/api/trips/" + id)).andExpect(jsonPath("$.title", is("合歡山 測試行程")));
        mockMvc.perform(delete("/api/trips/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/trips/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidTripsAreRejected() throws Exception {
        // 沒有名稱 / No title
        mockMvc.perform(post("/api/trips").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placeId\":1,\"title\":\" \",\"startAt\":\"2026-12-26T05:00:00\"}"))
                .andExpect(status().isBadRequest());
        // 不存在的地點 / Unknown place
        mockMvc.perform(post("/api/trips").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placeId\":9999,\"title\":\"x\",\"startAt\":\"2026-12-26T05:00:00\"}"))
                .andExpect(status().isBadRequest());
        // 已準備比總數多 / More packed than total
        mockMvc.perform(post("/api/trips").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placeId\":1,\"title\":\"x\",\"startAt\":\"2026-12-26T05:00:00\",\"gearPacked\":5,\"gearTotal\":2}"))
                .andExpect(status().isBadRequest());
    }
}
