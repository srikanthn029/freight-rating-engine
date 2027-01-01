package com.freight.rating_engine.kafka;

import com.freight.rating_engine.dto.event.QuoteCalculatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuoteEventProducer {

    private final KafkaTemplate<String, QuoteCalculatedEvent> kafkaTemplate;

    @Value("${app.kafka.topics.quote-calculated}")
    private String quoteCalculatedTopic;

    public void publishQuoteCalculated(QuoteCalculatedEvent event) {
        String partitionKey = event.origin() + "-" + event.destination();

        kafkaTemplate.send(quoteCalculatedTopic, partitionKey, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        var meta = result.getRecordMetadata();
                        log.info("Kafka PRODUCED quoteId={} lane={} -> topic={} partition={} offset={}",
                                event.quoteId(), partitionKey, meta.topic(), meta.partition(), meta.offset());
                    } else {
                        log.error("Kafka FAILED to publish quoteId={} lane={}",
                                event.quoteId(), partitionKey, ex);
                    }
                });
    }
}