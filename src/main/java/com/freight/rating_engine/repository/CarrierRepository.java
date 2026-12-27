package com.freight.rating_engine.repository;

import com.freight.rating_engine.entity.Carrier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CarrierRepository extends JpaRepository<Carrier, Long> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<Carrier> findByCodeIgnoreCase(String code);
}