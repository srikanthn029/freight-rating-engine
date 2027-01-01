package com.freight.rating_engine.service;

import com.freight.rating_engine.dto.cache.CachedRateRule;
import com.freight.rating_engine.dto.request.CreateRateRuleRequest;
import com.freight.rating_engine.dto.response.RateRuleResponse;
import com.freight.rating_engine.entity.Carrier;
import com.freight.rating_engine.entity.RateRule;
import com.freight.rating_engine.enums.TransportMode; // <-- replace if your enum has a different name
import com.freight.rating_engine.exception.InvalidRequestException;
import com.freight.rating_engine.exception.ResourceNotFoundException;
import com.freight.rating_engine.repository.CarrierRepository;
import com.freight.rating_engine.repository.RateRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RateRuleService {

    private final RateRuleRepository rateRuleRepository;
    private final CarrierRepository carrierRepository;

    @Transactional(readOnly = true)
    @Cacheable(
            value = "rateRules",
            key = "#origin + ':' + #destination + ':' + #mode + ':' + #weight.stripTrailingZeros().toPlainString() + ':' + #shipmentDate",
            unless = "#result.isEmpty()"
    )
    public List<CachedRateRule> getMatchingActiveRules(
            String origin,
            String destination,
            TransportMode mode,
            BigDecimal weight,
            LocalDate shipmentDate
    ) {
        return rateRuleRepository.findMatchingActiveRules(origin, destination, mode, weight, shipmentDate)
                .stream()
                .map(rule -> CachedRateRule.builder()
                        .carrierId(rule.getCarrier().getId())
                        .carrierName(rule.getCarrier().getName())
                        .carrierCode(rule.getCarrier().getCode())
                        .baseRate(rule.getBaseRate())
                        .fuelSurchargePct(rule.getFuelSurchargePct())
                        .build())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional
    @CacheEvict(value = "rateRules", allEntries = true)
    public RateRuleResponse createRateRule(CreateRateRuleRequest request) {
        if (request.maxWeight().compareTo(request.minWeight()) < 0) {
            throw new InvalidRequestException("maxWeight must be greater than or equal to minWeight");
        }
        if (request.effectiveTo().isBefore(request.effectiveFrom())) {
            throw new InvalidRequestException("effectiveTo must be on or after effectiveFrom");
        }

        Carrier carrier = carrierRepository.findById(request.carrierId())
                .orElseThrow(() -> new ResourceNotFoundException("Carrier not found with id: " + request.carrierId()));

        RateRule rule = RateRule.builder()
                .carrier(carrier)
                .origin(request.origin().trim().toUpperCase())
                .destination(request.destination().trim().toUpperCase())
                .mode(request.mode())
                .minWeight(request.minWeight())
                .maxWeight(request.maxWeight())
                .baseRate(request.baseRate())
                .fuelSurchargePct(request.fuelSurchargePct())
                .effectiveFrom(request.effectiveFrom())
                .effectiveTo(request.effectiveTo())
                .build();

        RateRule saved = rateRuleRepository.save(rule);
        return new RateRuleResponse(
                saved.getId(),
                carrier.getId(),
                carrier.getName(),
                carrier.getCode(),
                saved.getOrigin(),
                saved.getDestination(),
                saved.getMode(),
                saved.getMinWeight(),
                saved.getMaxWeight(),
                saved.getBaseRate(),
                saved.getFuelSurchargePct(),
                saved.getEffectiveFrom(),
                saved.getEffectiveTo()
        );
    }
}