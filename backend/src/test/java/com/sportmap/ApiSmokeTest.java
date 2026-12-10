package com.sportmap;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 骨架冒煙測試：確認後端能啟動、API 能回資料。
 * Skeleton smoke tests: the backend starts and the APIs answer.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthIsOk() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ok")));
    }

    @Test
    void placesAreSeeded() throws Exception {
        mockMvc.perform(get("/api/places"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(12)));
    }

    @Test
    void placesCanBeFilteredBySport() throws Exception {
        mockMvc.perform(get("/api/places").param("sport", "HIKE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].sportType", everyItem(is("HIKE"))));
    }

    @Test
    void placeDetailHasElevationDistanceAndDifficulty() throws Exception {
        mockMvc.perform(get("/api/places/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("合歡山主峰")))
                .andExpect(jsonPath("$.township", is("仁愛鄉")))
                .andExpect(jsonPath("$.elevationM", is(3417)))
                .andExpect(jsonPath("$.distanceKm", is(2.2)))
                .andExpect(jsonPath("$.difficulty", is("入門")));
    }

    @Test
    void unknownPlaceIs404() throws Exception {
        mockMvc.perform(get("/api/places/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminPageShowsPlaceCount() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("地點總數")));
    }
}
