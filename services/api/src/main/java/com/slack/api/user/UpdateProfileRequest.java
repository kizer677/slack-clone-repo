package com.slack.api.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// The request body for PATCH /api/users/me.
// A Java record gives us an immutable DTO with no boilerplate,
// exactly like RegisterRequest and LoginRequest in the auth package.
public record UpdateProfileRequest(
        @NotBlank @Size(min = 1, max = 100) String displayName) {}
