package com.sportssettlement.settlement.service;

import com.sportssettlement.settlement.model.Bet;
import com.sportssettlement.settlement.repository.BetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BetMatchingService {

    private final BetRepository betRepository;

    public List<Bet> findMatchingBets(String eventId) {
        log.info("Finding matching bets for eventId: {}", eventId);
        
        List<Bet> matchingBets = betRepository.findByEventId(eventId);
        
        log.info("Found {} matching bets for eventId: {}", matchingBets.size(), eventId);
        
        return matchingBets;
    }
}