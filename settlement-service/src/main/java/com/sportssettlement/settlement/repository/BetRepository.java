package com.sportssettlement.settlement.repository;

import com.sportssettlement.settlement.model.Bet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BetRepository extends JpaRepository<Bet, String> {
    
    List<Bet> findByEventId(String eventId);
}