package com.sportssettlement.settlement.model;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BetSettlement {
    
    private String betId;
    private String userId;
    private String eventId;
    private String predictedWinnerId;
    private String actualWinnerId;
    private Double betAmount;
}