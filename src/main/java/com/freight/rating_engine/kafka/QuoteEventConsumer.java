package com.freight.rating_engine.kafka;

import com.freight.rating_engine.dto.event.QuoteCalculatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class QuoteEventConsumer {

    @KafkaListener(
            topics = "${app.kafka.topics.quote-calculated}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handleQuoteCalculated(
            QuoteCalculatedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Kafka CONSUMED quoteId={} route={}->{} carrier={} totalCost={} [partition={}, offset={}]",
                event.quoteId(),
                event.origin(),
                event.destination(),
                event.selectedCarrierCode(),
                event.totalCost(),
                partition,
                offset);
    }
}