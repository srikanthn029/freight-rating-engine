package com.freight.rating_engine.repository;

import com.freight.rating_engine.entity.RateRule;
import com.freight.rating_engine.enums.TransportMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface RateRuleRepository extends JpaRepository<RateRule, Long> {

    @Query("""
            SELECT r FROM RateRule r
            JOIN FETCH r.carrier c
            WHERE UPPER(r.origin) = UPPER(:origin)
              AND UPPER(r.destination) = UPPER(:destination)
              AND r.mode = :mode
              AND :weight BETWEEN r.minWeight AND r.maxWeight
              AND :shipmentDate BETWEEN r.effectiveFrom AND r.effectiveTo
              AND c.active = true
            """)
    List<RateRule> findMatchingActiveRules(
            @Param("origin") String origin,
            @Param("destination") String destination,
            @Param("mode") TransportMode mode,
            @Param("weight") BigDecimal weight,
            @Param("shipmentDate") LocalDate shipmentDate
    );
}