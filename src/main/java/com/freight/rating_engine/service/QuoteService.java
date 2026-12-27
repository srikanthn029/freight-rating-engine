package com.freight.rating_engine.service;

import com.freight.rating_engine.dto.request.QuoteCalculateRequest;
import com.freight.rating_engine.dto.response.CarrierQuoteOption;
import com.freight.rating_engine.dto.response.QuoteCalculateResponse;
import com.freight.rating_engine.dto.response.QuoteHistoryResponse;
import com.freight.rating_engine.entity.Carrier;
import com.freight.rating_engine.entity.QuoteHistory;
import com.freight.rating_engine.entity.RateRule;
import com.freight.rating_engine.exception.ResourceNotFoundException;
import com.freight.rating_engine.repository.QuoteHistoryRepository;
import com.freight.rating_engine.repository.RateRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuoteService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final RateRuleRepository rateRuleRepository;
    private final QuoteHistoryRepository quoteHistoryRepository;

    @Transactional
    public QuoteCalculateResponse calculateQuote(QuoteCalculateRequest request) {
        String origin = request.origin().trim().toUpperCase();
        String destination = request.destination().trim().toUpperCase();
        LocalDate shipmentDate = request.shipmentDate() != null ? request.shipmentDate() : LocalDate.now();

        List<RateRule> matchingRules = rateRuleRepository.findMatchingActiveRules(
                origin, destination, request.mode(), request.weight(), shipmentDate
        );

        if (matchingRules.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No active rate rules found for route " + origin + " -> " + destination
                            + " (" + request.mode() + ", weight: " + request.weight() + ")"
            );
        }

        List<CarrierQuoteOption> options = matchingRules.stream()
                .map(this::toQuoteOption)
                .sorted(Comparator.comparing(CarrierQuoteOption::totalCost))
                .toList();

        CarrierQuoteOption bestOption = options.getFirst();

        Carrier selectedCarrier = matchingRules.stream()
                .map(RateRule::getCarrier)
                .filter(c -> c.getId().equals(bestOption.carrierId()))
                .findFirst()
                .orElseThrow();

        QuoteHistory history = QuoteHistory.builder()
                .origin(origin)
                .destination(destination)
                .weight(request.weight())
                .selectedCarrier(selectedCarrier)
                .totalCost(bestOption.totalCost())
                .build();

        QuoteHistory saved = quoteHistoryRepository.save(history);

        return new QuoteCalculateResponse(
                saved.getId(),
                saved.getOrigin(),
                saved.getDestination(),
                request.mode(),
                saved.getWeight(),
                bestOption,
                options,
                saved.getCalculatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<QuoteHistoryResponse> getQuoteHistory(Pageable pageable) {
        return quoteHistoryRepository.findAllByOrderByCalculatedAtDesc(pageable)
                .map(h -> new QuoteHistoryResponse(
                        h.getId(),
                        h.getOrigin(),
                        h.getDestination(),
                        h.getWeight(),
                        h.getSelectedCarrier().getId(),
                        h.getSelectedCarrier().getName(),
                        h.getSelectedCarrier().getCode(),
                        h.getTotalCost(),
                        h.getCalculatedAt()
                ));
    }

    private CarrierQuoteOption toQuoteOption(RateRule rule) {
        BigDecimal baseRate = rule.getBaseRate().setScale(2, RoundingMode.HALF_UP);
        BigDecimal fuelAmount = baseRate
                .multiply(rule.getFuelSurchargePct())
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal totalCost = baseRate.add(fuelAmount).setScale(2, RoundingMode.HALF_UP);

        return new CarrierQuoteOption(
                rule.getCarrier().getId(),
                rule.getCarrier().getName(),
                rule.getCarrier().getCode(),
                baseRate,
                rule.getFuelSurchargePct(),
                fuelAmount,
                totalCost
        );
    }
}