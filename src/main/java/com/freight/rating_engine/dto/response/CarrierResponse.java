package com.freight.rating_engine.dto.response;

import java.time.Instant;

public record CarrierResponse(
        Long id,
        String name,
        String code,
        boolean active,
        Instant createdAt
) {}