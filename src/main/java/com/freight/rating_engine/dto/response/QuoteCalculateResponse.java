package com.freight.rating_engine.dto.response;

import com.freight.rating_engine.enums.TransportMode;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record QuoteCalculateResponse(
        Long quoteId,
        String origin,
        String destination,
        TransportMode mode,
        BigDecimal weight,
        CarrierQuoteOption selectedQuote,
        List<CarrierQuoteOption> allOptions,
        Instant calculatedAt
) {}