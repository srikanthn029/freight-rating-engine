package com.freight.rating_engine.controller;

import com.freight.rating_engine.dto.request.CreateCarrierRequest;
import com.freight.rating_engine.dto.response.CarrierResponse;
import com.freight.rating_engine.service.CarrierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carriers")
@RequiredArgsConstructor
public class CarrierController {

    private final CarrierService carrierService;

    @PostMapping
    public ResponseEntity<CarrierResponse> createCarrier(@Valid @RequestBody CreateCarrierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carrierService.createCarrier(request));
    }
}