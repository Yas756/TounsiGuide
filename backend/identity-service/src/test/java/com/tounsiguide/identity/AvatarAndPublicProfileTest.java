package com.tounsiguide.identity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Profile pictures (PUT/DELETE /api/v1/users/me/avatar) and the public profiles (GET /api/v1/users/public). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AvatarAndPublicProfileTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    private JsonNode register(String email, String name) throws Exception {
        String body = """
                {"email":"%s","displayName":"%s","password":"Password123"}""".formatted(email, name);
        MvcResult result = mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.avatarUrl").value(nullValue()))
                .andReturn();
        return om.readTree(result.getResponse().getContentAsString());
    }

    private static String bearer(JsonNode auth) {
        return "Bearer " + auth.get("accessToken").asText();
    }

    private static String avatarBody(String mediaId) {
        return "{\"mediaId\":\"" + mediaId + "\"}";
    }

    @Test
    void aMemberSetsThenRemovesTheirPictureAndEveryAccountResponseCarriesIt() throws Exception {
        JsonNode auth = register("avatar@example.com", "Amel");
        String mediaId = UUID.randomUUID().toString();
        String url = "/api/v1/media/" + mediaId + "/file";

        mvc.perform(put("/api/v1/users/me/avatar").header("Authorization", bearer(auth))
                        .contentType(MediaType.APPLICATION_JSON).content(avatarBody(mediaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarUrl").value(url))
                .andExpect(jsonPath("$.email").value("avatar@example.com"));

        mvc.perform(get("/api/v1/users/me").header("Authorization", bearer(auth)))
                .andExpect(jsonPath("$.avatarUrl").value(url));
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"avatar@example.com\",\"password\":\"Password123\"}"))
                .andExpect(jsonPath("$.user.avatarUrl").value(url));
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + auth.get("refreshToken").asText() + "\"}"))
                .andExpect(jsonPath("$.user.avatarUrl").value(url));

        mvc.perform(delete("/api/v1/users/me/avatar").header("Authorization", bearer(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarUrl").value(nullValue()));
    }

    @Test
    void anInvalidMediaIdIsABadRequest() throws Exception {
        JsonNode auth = register("bad-avatar@example.com", "Bilel");

        mvc.perform(put("/api/v1/users/me/avatar").header("Authorization", bearer(auth))
                        .contentType(MediaType.APPLICATION_JSON).content(avatarBody("../../etc/passwd")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.mediaId").value("Identifiant de photo invalide"));
        mvc.perform(put("/api/v1/users/me/avatar").header("Authorization", bearer(auth))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.mediaId").exists());
    }

    @Test
    void changingThePictureNeedsAToken() throws Exception {
        mvc.perform(put("/api/v1/users/me/avatar").contentType(MediaType.APPLICATION_JSON)
                        .content(avatarBody(UUID.randomUUID().toString())))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/v1/users/me/avatar")).andExpect(status().isUnauthorized());
    }

    @Test
    void publicProfilesNeedNoTokenAndOnlyGiveTheNameAndPicture() throws Exception {
        JsonNode first = register("public1@example.com", "Chiraz");
        JsonNode second = register("public2@example.com", "Dali");
        String firstId = first.get("user").get("id").asText();
        String secondId = second.get("user").get("id").asText();
        String mediaId = UUID.randomUUID().toString();
        mvc.perform(put("/api/v1/users/me/avatar").header("Authorization", bearer(first))
                        .contentType(MediaType.APPLICATION_JSON).content(avatarBody(mediaId)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/users/public").param("ids", secondId + ",unknown-id," + firstId + "," + firstId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(secondId))
                .andExpect(jsonPath("$[0].displayName").value("Dali"))
                .andExpect(jsonPath("$[0].avatarUrl").value(nullValue()))
                .andExpect(jsonPath("$[1].displayName").value("Chiraz"))
                .andExpect(jsonPath("$[1].avatarUrl").value("/api/v1/media/" + mediaId + "/file"))
                .andExpect(jsonPath("$[0].email").doesNotExist())
                .andExpect(jsonPath("$[0].roles").doesNotExist())
                .andExpect(jsonPath("$[1].email").doesNotExist())
                .andExpect(jsonPath("$[1].createdAt").doesNotExist());
    }

    @Test
    void publicProfilesWithoutIdsIsAnEmptyList() throws Exception {
        mvc.perform(get("/api/v1/users/public"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void moreThanOneHundredIdsIsABadRequest() throws Exception {
        String ids = IntStream.rangeClosed(1, 101).mapToObj(i -> "id-" + i).collect(Collectors.joining(","));
        mvc.perform(get("/api/v1/users/public").param("ids", ids))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("100 identifiants au maximum"));
    }

    @Test
    void theAdminListShowsTheAvatarUrlField() throws Exception {
        MvcResult login = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@tounsiguide.test\",\"password\":\"AdminPassword123\"}"))
                .andExpect(status().isOk()).andReturn();
        JsonNode admin = om.readTree(login.getResponse().getContentAsString());

        mvc.perform(get("/api/v1/admin/users").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0]").exists())
                .andExpect(jsonPath("$.content[0].avatarUrl").hasJsonPath());
    }

    @Test
    void otherUserEndpointsStayPrivate() throws Exception {
        mvc.perform(get("/api/v1/users/" + UUID.randomUUID())).andExpect(status().isUnauthorized());
    }
}
