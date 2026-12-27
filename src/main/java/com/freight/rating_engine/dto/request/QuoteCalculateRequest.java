package com.freight.rating_engine.dto.request;

import com.freight.rating_engine.enums.TransportMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record QuoteCalculateRequest(
        @NotBlank(message = "Origin is required")
        String origin,

        @NotBlank(message = "Destination is required")
        String destination,

        @NotNull(message = "Transport mode is required")
        TransportMode mode,

        @NotNull(message = "Weight is required")
        @Positive(message = "Weight must be greater than 0")
        BigDecimal weight,

        LocalDate shipmentDate // optional; defaults to today if null
) {}