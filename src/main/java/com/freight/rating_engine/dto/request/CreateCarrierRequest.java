package com.freight.rating_engine.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCarrierRequest(
        @NotBlank(message = "Carrier name is required")
        @Size(max = 100, message = "Carrier name must be at most 100 characters")
        String name,

        @NotBlank(message = "Carrier code is required")
        @Size(max = 20, message = "Carrier code must be at most 20 characters")
        String code
) {}