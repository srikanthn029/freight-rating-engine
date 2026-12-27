package com.freight.rating_engine.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record QuoteHistoryResponse(
        Long id,
        String origin,
        String destination,
        BigDecimal weight,
        Long selectedCarrierId,
        String selectedCarrierName,
        String selectedCarrierCode,
        BigDecimal totalCost,
        Instant calculatedAt
) {}