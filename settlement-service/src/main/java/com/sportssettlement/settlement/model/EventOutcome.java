package com.sportssettlement.settlement.model;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventOutcome {
    
    private String eventId;
    private String eventName;
    private String winnerId;
}