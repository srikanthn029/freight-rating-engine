package com.freight.rating_engine.dto.request;

import com.freight.rating_engine.enums.TransportMode;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateRateRuleRequest(
        @NotNull(message = "Carrier ID is required")
        Long carrierId,

        @NotBlank(message = "Origin is required")
        @Size(max = 50)
        String origin,

        @NotBlank(message = "Destination is required")
        @Size(max = 50)
        String destination,

        @NotNull(message = "Transport mode is required")
        TransportMode mode,

        @NotNull(message = "Min weight is required")
        @DecimalMin(value = "0.00", message = "Min weight cannot be negative")
        BigDecimal minWeight,

        @NotNull(message = "Max weight is required")
        @Positive(message = "Max weight must be greater than 0")
        BigDecimal maxWeight,

        @NotNull(message = "Base rate is required")
        @Positive(message = "Base rate must be greater than 0")
        BigDecimal baseRate,

        @NotNull(message = "Fuel surcharge percentage is required")
        @DecimalMin(value = "0.00", message = "Fuel surcharge cannot be negative")
        @DecimalMax(value = "100.00", message = "Fuel surcharge cannot exceed 100%")
        BigDecimal fuelSurchargePct,

        @NotNull(message = "Effective from date is required")
        LocalDate effectiveFrom,

        @NotNull(message = "Effective to date is required")
        LocalDate effectiveTo
) {}