package com.freight.rating_engine.dto.event;

import java.math.BigDecimal;
import java.time.Instant;

public record QuoteCalculatedEvent(
        Long quoteId,
        String origin,
        String destination,
        String mode,
        BigDecimal weight,
        String selectedCarrierCode,
        BigDecimal totalCost,
        Instant calculatedAt
) {}