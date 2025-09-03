package com.sportssettlement.settlement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "bets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bet {
    
    @Id
    private String betId;
    
    @Column(nullable = false)
    private String userId;
    
    @Column(nullable = false, name = "event_id")
    private String eventId;
    
    @Column(nullable = false, name = "event_winner_id")
    private String eventWinnerId;
    
    @Column(nullable = false, name = "bet_amount")
    private Double betAmount;
}