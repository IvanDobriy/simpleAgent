package com.example.userapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired BCryptPasswordEncoder passwords;

    @Test
    void seedDataAndAuditAreAvailable() throws Exception {
        mvc.perform(get("/api/users").param("username", "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.services.length()").value(3));
        mvc.perform(get("/api/users/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
        mvc.perform(get("/api/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6));
        mvc.perform(get("/api/users/1/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
        mvc.perform(get("/api/audit").param("action", "BLOCK").param("userId", "4").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].action").value("BLOCK"));
        assertThat(passwords.matches("password", jdbc.queryForObject(
                "SELECT password_hash FROM users WHERE id = 1", String.class))).isTrue();
    }

    @Test
    void registrationStatusChangesAndServiceHistoryAreAudited() throws Exception {
        String registration = """
                {"username":"tester","email":"tester@example.com","password":"test-password"}
                """;
        mvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        Long id = jdbc.queryForObject("SELECT id FROM users WHERE username = 'tester'", Long.class);
        assertThat(passwords.matches("test-password", jdbc.queryForObject(
                "SELECT password_hash FROM users WHERE id = ?", String.class, id))).isTrue();
        mvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.path").value("/api/users/register"));
        mvc.perform(patch("/api/users/{id}/block", id)).andExpect(status().isOk());
        mvc.perform(patch("/api/users/{id}/block", id)).andExpect(status().isConflict());
        mvc.perform(patch("/api/users/{id}/unblock", id)).andExpect(status().isOk());

        mvc.perform(post("/api/users/{id}/services/1", id)).andExpect(status().isCreated());
        mvc.perform(post("/api/users/{id}/services/1", id)).andExpect(status().isConflict());
        mvc.perform(delete("/api/users/{id}/services/1", id)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/users/{id}/services/1", id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/users/{id}/services", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(post("/api/users/{id}/services/1", id)).andExpect(status().isCreated());
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM user_services WHERE user_id = ? AND active = 0 AND removed_at IS NOT NULL
                """, Integer.class, id)).isEqualTo(1);
        mvc.perform(get("/api/users/{id}/audit", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6));
        mvc.perform(get("/api/audit").param("action", "SERVICE_REMOVED").param("userId", id.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].details").value("SMS"));
    }

    @Test
    void validationAndMissingResourcesUseTheErrorEnvelope() throws Exception {
        mvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/users/register"));
        mvc.perform(get("/api/services/999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/users/999/services/1")).andExpect(status().isNotFound());
        mvc.perform(get("/api/audit").param("action", "INVALID")).andExpect(status().isBadRequest());
    }
}
