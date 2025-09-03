package com.sportssettlement.eventapi.controller;

import com.sportssettlement.eventapi.model.EventOutcome;
import com.sportssettlement.eventapi.model.EventResultRequest;
import com.sportssettlement.eventapi.service.KafkaPublisherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Slf4j
public class EventController {

    private final KafkaPublisherService kafkaPublisherService;

    @PostMapping("/events/{eventId}/results")
    public ResponseEntity<Void> submitEventResult(
            @PathVariable String eventId,
            @Valid @RequestBody EventResultRequest request) {
        
        log.info("Received event result submission: eventId={}, eventName={}, winnerId={}", 
                eventId, request.getEventName(), request.getWinnerId());
        
        EventOutcome eventOutcome = new EventOutcome(eventId, request.getEventName(), request.getWinnerId());
        kafkaPublisherService.publishEventOutcome(eventOutcome);
        
        return ResponseEntity.accepted().build();
    }
    
}