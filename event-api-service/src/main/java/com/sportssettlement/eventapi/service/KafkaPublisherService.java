package com.sportssettlement.eventapi.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportssettlement.eventapi.model.EventOutcome;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaPublisherService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    private static final String TOPIC = "event-outcomes";

    public void publishEventOutcome(EventOutcome eventOutcome) {
        try {
            String message = objectMapper.writeValueAsString(eventOutcome);
            kafkaTemplate.send(TOPIC, eventOutcome.getEventId(), message);
            log.info("Published event outcome to Kafka: eventId={}, winnerId={}", 
                    eventOutcome.getEventId(), eventOutcome.getWinnerId());
        } catch (Exception e) {
            log.error("Failed to publish event outcome to Kafka: eventId={}", 
                    eventOutcome.getEventId(), e);
            throw new RuntimeException("Failed to publish event outcome", e);
        }
    }
}