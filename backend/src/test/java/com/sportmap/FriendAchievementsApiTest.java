package com.sportmap;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportmap.auth.UserRepository;
import com.sportmap.common.CurrentUser;
import com.sportmap.gamification.UserAchievementRepository;
import com.sportmap.profile.PrivacyService;

import jakarta.servlet.Filter;

/**
 * 第二輪第 4 份：別人的徽章、徽章和哪些地點有關。
 * 用 DemoFriendSeeder 的示範好友：阿哲（公開）、大熊（不公開徽章）。
 *
 * Round 2, share 4: someone else's badges, and the places related to a badge. Uses DemoFriendSeeder's friends:
 * 阿哲 (public) and 大熊 (badges private).
 */
@SpringBootTest
class FriendAchievementsApiTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserAchievementRepository userAchievementRepository;

    @Autowired
    private PrivacyService privacyService;

    private MockMvc signedOut() {
        Filter[] filters = context.getBeansOfType(Filter.class).values().toArray(new Filter[0]);
        return MockMvcBuilders.webAppContextSetup(context).addFilters(filters).build();
    }

    // 用任一個示範帳號登入（密碼都是 hiking2026）/ Sign in as any demo account (password hiking2026)
    private MockMvc as(String account) throws Exception {
        String body = signedOut().perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"account\":\"" + account + "\",\"password\":\"hiking2026\",\"deviceName\":\"test\"}"))
                .andReturn().getResponse().getContentAsString();
        Filter[] filters = context.getBeansOfType(Filter.class).values().toArray(new Filter[0]);
        return MockMvcBuilders.webAppContextSetup(context).addFilters(filters)
                .defaultRequest(get("/").header("Authorization", "Bearer " + json.readTree(body).get("token").asText()))
                .build();
    }

    private JsonNode read(MockMvc mvc, String url) throws Exception {
        return json.readTree(mvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8));
    }

    private long idOf(String username) {
        return userRepository.findByUsername(username).orElseThrow().getId();
    }

    // ===== GET /api/users/{username}/achievements =====

    @Test
    void friendBadgesAreTheEarnedOnesOnly() throws Exception {
        JsonNode zhe = read(as("trail@example.com"), "/api/users/zhe_run/achievements");
        assertEquals(18, zhe.get("total").asInt());
        assertTrue(zhe.get("earned").asInt() > 0);
        assertEquals(zhe.get("earned").asInt(), zhe.get("badges").size());
        for (JsonNode b : zhe.get("badges")) {
            // 沒拿到的不能出現，才不會洩漏進度 / Nothing unearned, so no progress leaks
            assertTrue(b.get("earned").asBoolean(), b.toString());
            assertEquals(b.get("target").asInt(), b.get("current").asInt());
            assertTrue(b.hasNonNull("unlockedAt"));
        }
    }

    @Test
    void lookingAtSomeoneStoresNothingForThem() throws Exception {
        long zhe = idOf("zhe_run");
        int before = userAchievementRepository.findByUserId(zhe).size();
        read(as("trail@example.com"), "/api/users/zhe_run/achievements");
        assertEquals(before, userAchievementRepository.findByUserId(zhe).size());
    }

    @Test
    void publicBadgesNeedNoSignIn() throws Exception {
        signedOut().perform(get("/api/users/zhe_run/achievements")).andExpect(status().isOk());
        // 使用者名稱前面可以有 @、大小寫不分，和個人頁一樣 / A leading @ and capitals are fine, as on the profile page
        signedOut().perform(get("/api/users/@Zhe_Run/achievements")).andExpect(status().isOk());
    }

    @Test
    void privateBadgesAre403ExceptForTheOwner() throws Exception {
        as("trail@example.com").perform(get("/api/users/bear_hike/achievements"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("BADGES_PRIVATE")));
        signedOut().perform(get("/api/users/bear_hike/achievements")).andExpect(status().isForbidden());
        as("bear_hike").perform(get("/api/users/bear_hike/achievements")).andExpect(status().isOk());
    }

    @Test
    void unknownAndBlockedUsersAre404() throws Exception {
        MockMvc me = as("trail@example.com");
        me.perform(get("/api/users/no_such_person/achievements"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("USER_NOT_FOUND")));

        long hai = idOf("sea_hai");
        long trail = CurrentUser.DEMO_USER_ID;
        me.perform(get("/api/users/sea_hai/achievements")).andExpect(status().isOk());
        privacyService.block(hai, userRepository.findById(trail).orElseThrow().getUsername());
        try {
            me.perform(get("/api/users/sea_hai/achievements")).andExpect(status().isNotFound());
        } finally {
            privacyService.unblock(hai, trail);   // 還原，別的測試也會用到 / Restore for the other tests
        }
    }

    // ===== GET /api/achievements/{code}/places =====

    @Test
    void placesAgreeWithTheBadgePage() throws Exception {
        MockMvc me = as("trail@example.com");
        for (JsonNode b : read(me, "/api/achievements").get("badges")) {
            String code = b.get("code").asText();
            JsonNode map = read(me, "/api/achievements/" + code + "/places");
            assertEquals(b.get("current").asInt(), map.get("current").asInt(), code);
            assertEquals(b.get("target").asInt(), map.get("target").asInt(), code);
            assertEquals(b.get("earned").asBoolean(), map.get("earned").asBoolean(), code);
            assertEquals(b.get("unit").asText(), map.get("unit").asText(), code);
            assertTrue(map.get("places").size() > 0, code);
            // 數地點的徽章：打勾的地點數就是進度 / For badges that count places, ticked places equal the progress
            if ("個地點".equals(b.get("unit").asText()) && !b.get("earned").asBoolean()) {
                int lit = 0;
                for (JsonNode p : map.get("places")) {
                    lit += p.get("lit").asBoolean() ? 1 : 0;
                }
                assertEquals(b.get("current").asInt(), lit, code);
            }
        }
    }

    @Test
    void onlyRelatedPlacesAreListed() throws Exception {
        MockMvc me = as("trail@example.com");
        me.perform(get("/api/achievements/BAIYUE_THREE/places"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unit", is("座百岳")))
                .andExpect(jsonPath("$.anyPlace", is(false)));

        // 百岳收藏家只列百岳 / 百岳收藏家 lists 100-peaks places only
        JsonNode places = read(me, "/api/places");
        for (JsonNode p : read(me, "/api/achievements/BAIYUE_THREE/places").get("places")) {
            JsonNode place = null;
            for (JsonNode candidate : places) {
                if (candidate.get("id").asLong() == p.get("placeId").asLong()) {
                    place = candidate;
                }
            }
            assertNotNull(place);
            assertTrue(place.hasNonNull("baiyueRank"), place.toString());
        }

        // 夜行者只看時間，任何地點都算 / 夜行者 only looks at the time, so any place counts
        me.perform(get("/api/achievements/NIGHT_OWL/places"))
                .andExpect(jsonPath("$.anyPlace", is(true)))
                .andExpect(jsonPath("$.places", hasSize(places.size())));
    }

    @Test
    void placesNeedSignInAndAKnownBadge() throws Exception {
        signedOut().perform(get("/api/achievements/NORTH_MASTER/places")).andExpect(status().isUnauthorized());
        as("trail@example.com").perform(get("/api/achievements/NO_SUCH/places"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("BADGE_NOT_FOUND")));
    }
}
