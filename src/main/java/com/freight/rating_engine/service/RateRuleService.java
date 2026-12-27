package com.freight.rating_engine.service;

import com.freight.rating_engine.dto.request.CreateRateRuleRequest;
import com.freight.rating_engine.dto.response.RateRuleResponse;
import com.freight.rating_engine.entity.Carrier;
import com.freight.rating_engine.entity.RateRule;
import com.freight.rating_engine.exception.InvalidRequestException;
import com.freight.rating_engine.exception.ResourceNotFoundException;
import com.freight.rating_engine.repository.CarrierRepository;
import com.freight.rating_engine.repository.RateRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RateRuleService {

    private final RateRuleRepository rateRuleRepository;
    private final CarrierRepository carrierRepository;

    @Transactional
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