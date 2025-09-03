package com.sportssettlement.settlement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportssettlement.settlement.model.BetSettlement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RocketMQPublisherService {

    private final RocketMQTemplate rocketMQTemplate;
    private final ObjectMapper objectMapper;
    
    private static final String TOPIC = "bet-settlements";

    public void publishBetSettlement(BetSettlement betSettlement) {
        try {
            String message = objectMapper.writeValueAsString(betSettlement);
            rocketMQTemplate.convertAndSend(TOPIC, message);
            
            log.info("Published bet settlement to RocketMQ: betId={}, eventId={}, userId={}", 
                    betSettlement.getBetId(), betSettlement.getEventId(), betSettlement.getUserId());
                    
        } catch (Exception e) {
            log.error("Failed to publish bet settlement to RocketMQ: betId={}", 
                    betSettlement.getBetId(), e);
            throw new RuntimeException("Failed to publish bet settlement", e);
        }
    }
}