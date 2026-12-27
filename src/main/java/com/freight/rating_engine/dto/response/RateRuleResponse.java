package com.freight.rating_engine.dto.response;

import com.freight.rating_engine.enums.TransportMode;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RateRuleResponse(
        Long id,
        Long carrierId,
        String carrierName,
        String carrierCode,
        String origin,
        String destination,
        TransportMode mode,
        BigDecimal minWeight,
        BigDecimal maxWeight,
        BigDecimal baseRate,
        BigDecimal fuelSurchargePct,
        LocalDate effectiveFrom,
        LocalDate effectiveTo
) {}