package com.sportssettlement.eventapi.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EventResultRequest {
    
    @NotBlank(message = "Event name is required")
    private String eventName;
    
    @NotBlank(message = "Winner ID is required")
    private String winnerId;
}