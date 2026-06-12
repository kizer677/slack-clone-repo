package com.slack.api.user;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.slack.api.auth.AuthResponse;
import com.slack.api.auth.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // -----------------------------------------------------------------------
    // Helper: register a new user and return the JWT token from the response.
    // Each test uses a unique email so H2 unique-constraint errors never bleed
    // between tests (the test DB is shared within a test run).
    // -----------------------------------------------------------------------
    private String registerAndGetToken(String email, String displayName) throws Exception {
        RegisterRequest req = new RegisterRequest(email, "password123", displayName);

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        AuthResponse auth = objectMapper.readValue(
                result.getResponse().getContentAsString(), AuthResponse.class);
        return auth.token();
    }

    // -----------------------------------------------------------------------
    // Test 1 — happy path: authenticated user updates their display name
    // -----------------------------------------------------------------------
    @Test
    void updateProfile_succeeds_forAuthenticatedUser() throws Exception {
        String token = registerAndGetToken("update-ok@example.com", "OldName");

        UpdateProfileRequest body = new UpdateProfileRequest("NewName");

        mockMvc.perform(patch("/api/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", notNullValue()))
                .andExpect(jsonPath("$.email", is("update-ok@example.com")))
                .andExpect(jsonPath("$.displayName", is("NewName")));
    }

    // -----------------------------------------------------------------------
    // Test 2 — no Authorization header → Spring Security returns 401
    // before our controller code even runs
    // -----------------------------------------------------------------------
    @Test
    void updateProfile_returns401_whenNoToken() throws Exception {
        UpdateProfileRequest body = new UpdateProfileRequest("DoesNotMatter");

        mockMvc.perform(patch("/api/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());
    }

    // -----------------------------------------------------------------------
    // Test 3 — garbage token → JwtAuthFilter rejects it → 401
    // -----------------------------------------------------------------------
    @Test
    void updateProfile_returns401_whenTokenIsInvalid() throws Exception {
        UpdateProfileRequest body = new UpdateProfileRequest("DoesNotMatter");

        mockMvc.perform(patch("/api/users/me")
                        .header("Authorization", "Bearer this.is.not.a.valid.jwt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());
    }

    // -----------------------------------------------------------------------
    // Test 4 — blank displayName → Bean Validation fires → 400 with fieldErrors
    // (same shape as the auth endpoint validation errors)
    // -----------------------------------------------------------------------
    @Test
    void updateProfile_returns400_whenDisplayNameIsBlank() throws Exception {
        String token = registerAndGetToken("update-blank@example.com", "SomeName");

        UpdateProfileRequest body = new UpdateProfileRequest("   ");  // blank after trim

        mockMvc.perform(patch("/api/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.displayName", notNullValue()));
    }

    // -----------------------------------------------------------------------
    // Test 5 — displayName exceeds 100 chars → 400 with fieldErrors
    // -----------------------------------------------------------------------
    @Test
    void updateProfile_returns400_whenDisplayNameTooLong() throws Exception {
        String token = registerAndGetToken("update-long@example.com", "SomeName");

        String tooLong = "x".repeat(101);
        UpdateProfileRequest body = new UpdateProfileRequest(tooLong);

        mockMvc.perform(patch("/api/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.displayName", notNullValue()));
    }
}
