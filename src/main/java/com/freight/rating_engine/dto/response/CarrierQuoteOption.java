package com.freight.rating_engine.dto.response;

import java.math.BigDecimal;

public record CarrierQuoteOption(
        Long carrierId,
        String carrierName,
        String carrierCode,
        BigDecimal baseRate,
        BigDecimal fuelSurchargePct,
        BigDecimal fuelSurchargeAmount,
        BigDecimal totalCost
) {}