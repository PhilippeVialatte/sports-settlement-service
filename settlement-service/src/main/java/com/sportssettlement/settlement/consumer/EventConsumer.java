package com.sportssettlement.settlement.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportssettlement.settlement.model.Bet;
import com.sportssettlement.settlement.model.BetSettlement;
import com.sportssettlement.settlement.model.EventOutcome;
import com.sportssettlement.settlement.service.BetMatchingService;
import com.sportssettlement.settlement.service.RocketMQPublisherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventConsumer {

    private final BetMatchingService betMatchingService;
    private final RocketMQPublisherService rocketMQPublisherService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "event-outcomes", groupId = "settlement-service")
    public void processEventOutcome(String message) {
        try {
            log.info("Received event outcome message: {}", message);
            
            EventOutcome eventOutcome = objectMapper.readValue(message, EventOutcome.class);
            log.info("Processing event outcome: eventId={}, winnerId={}", 
                    eventOutcome.getEventId(), eventOutcome.getWinnerId());

            // Find matching bets
            List<Bet> matchingBets = betMatchingService.findMatchingBets(eventOutcome.getEventId());
            
            // Process each matching bet
            for (Bet bet : matchingBets) {
                BetSettlement betSettlement = new BetSettlement(
                    bet.getBetId(),
                    bet.getUserId(),
                    bet.getEventId(),
                    bet.getEventWinnerId(),
                    eventOutcome.getWinnerId(),
                    bet.getBetAmount()
                );
                
                rocketMQPublisherService.publishBetSettlement(betSettlement);
            }
            
            log.info("Completed processing event outcome: eventId={}, processed {} bets", 
                    eventOutcome.getEventId(), matchingBets.size());
                    
        } catch (Exception e) {
            log.error("Failed to process event outcome message: {}", message, e);
            throw new RuntimeException("Failed to process event outcome", e);
        }
    }
}