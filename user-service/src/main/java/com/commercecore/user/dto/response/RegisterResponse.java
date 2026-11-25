package com.commercecore.user.dto.response;

import java.time.Instant;
import java.util.UUID;

public record RegisterResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        Instant createdAt
) {
}
