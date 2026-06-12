package com.slack.api.user;

import java.util.UUID;

// What we return from PATCH /api/users/me after a successful update.

public record ProfileResponse(UUID userId, String email, String displayName) {}
