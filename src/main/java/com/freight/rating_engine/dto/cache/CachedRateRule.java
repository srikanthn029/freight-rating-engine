package com.freight.rating_engine.dto.cache;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CachedRateRule {
    private Long carrierId;
    private String carrierName;
    private String carrierCode;
    private BigDecimal baseRate;
    private BigDecimal fuelSurchargePct;
}