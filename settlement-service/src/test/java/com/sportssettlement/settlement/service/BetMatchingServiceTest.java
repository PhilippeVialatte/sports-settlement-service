package com.sportssettlement.settlement.service;

import com.sportssettlement.settlement.model.Bet;
import com.sportssettlement.settlement.repository.BetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BetMatchingServiceTest {

    @Mock
    private BetRepository betRepository;

    @InjectMocks
    private BetMatchingService betMatchingService;

    @Test
    void findMatchingBets_ReturnsMatchingBets() {
        // Given
        String eventId = "evt-123";
        List<Bet> expectedBets = Arrays.asList(
            new Bet("bet-1", "user-1", "evt-123", "team-a", 100.0),
            new Bet("bet-2", "user-2", "evt-123", "team-b", 50.0)
        );
        
        when(betRepository.findByEventId(eventId)).thenReturn(expectedBets);

        // When
        List<Bet> result = betMatchingService.findMatchingBets(eventId);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedBets);
    }

    @Test
    void findMatchingBets_NoMatchingBets_ReturnsEmptyList() {
        // Given
        String eventId = "evt-999";
        when(betRepository.findByEventId(eventId)).thenReturn(Arrays.asList());

        // When
        List<Bet> result = betMatchingService.findMatchingBets(eventId);

        // Then
        assertThat(result).isEmpty();
    }
}