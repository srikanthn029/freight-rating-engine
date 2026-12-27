package com.freight.rating_engine.controller;

import com.freight.rating_engine.dto.request.CreateRateRuleRequest;
import com.freight.rating_engine.dto.response.RateRuleResponse;
import com.freight.rating_engine.service.RateRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rates")
@RequiredArgsConstructor
public class RateRuleController {

    private final RateRuleService rateRuleService;

    @PostMapping
    public ResponseEntity<RateRuleResponse> createRateRule(@Valid @RequestBody CreateRateRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rateRuleService.createRateRule(request));
    }
}