package com.freight.rating_engine.service;

import com.freight.rating_engine.dto.request.CreateCarrierRequest;
import com.freight.rating_engine.dto.response.CarrierResponse;
import com.freight.rating_engine.entity.Carrier;
import com.freight.rating_engine.exception.DuplicateResourceException;
import com.freight.rating_engine.repository.CarrierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CarrierService {

    private final CarrierRepository carrierRepository;

    @Transactional
    public CarrierResponse createCarrier(CreateCarrierRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        if (carrierRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Carrier with code '" + normalizedCode + "' already exists");
        }

        Carrier carrier = Carrier.builder()
                .name(request.name().trim())
                .code(normalizedCode)
                .active(true)
                .build();

        Carrier saved = carrierRepository.save(carrier);
        return new CarrierResponse(
                saved.getId(),
                saved.getName(),
                saved.getCode(),
                saved.isActive(),
                saved.getCreatedAt()
        );
    }
}