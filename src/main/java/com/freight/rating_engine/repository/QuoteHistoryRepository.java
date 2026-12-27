package com.freight.rating_engine.repository;

import com.freight.rating_engine.entity.QuoteHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuoteHistoryRepository extends JpaRepository<QuoteHistory, Long> {

    @EntityGraph(attributePaths = {"selectedCarrier"})
    Page<QuoteHistory> findAllByOrderByCalculatedAtDesc(Pageable pageable);
}