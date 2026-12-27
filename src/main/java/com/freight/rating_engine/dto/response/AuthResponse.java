package com.freight.rating_engine.dto.response;

public record AuthResponse(
        String token,
        String username,
        String role
) {}