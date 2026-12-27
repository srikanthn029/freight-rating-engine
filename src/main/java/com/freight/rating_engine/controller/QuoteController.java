package com.freight.rating_engine.controller;

import com.freight.rating_engine.dto.request.QuoteCalculateRequest;
import com.freight.rating_engine.dto.response.QuoteCalculateResponse;
import com.freight.rating_engine.dto.response.QuoteHistoryResponse;
import com.freight.rating_engine.service.QuoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/quotes")
@RequiredArgsConstructor
public class QuoteController {

    private final QuoteService quoteService;

    @PostMapping("/calculate")
    public ResponseEntity<QuoteCalculateResponse> calculateQuote(@Valid @RequestBody QuoteCalculateRequest request) {
        return ResponseEntity.ok(quoteService.calculateQuote(request));
    }

    @GetMapping("/history")
    public ResponseEntity<Page<QuoteHistoryResponse>> getQuoteHistory(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(quoteService.getQuoteHistory(pageable));
    }
}