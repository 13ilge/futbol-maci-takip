package org.yazilimdogrulama.futbolmacitakip.service;

import org.yazilimdogrulama.futbolmacitakip.entity.Match;
import org.yazilimdogrulama.futbolmacitakip.repository.MatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private StandingsService standingsService;

    @InjectMocks
    private MatchService matchService;

    @Test
    void testFinishMatch_WhenMatchAlreadyFinished_ShouldThrowException() {

        Long matchId = 1L;
        Match existingMatch = new Match();
        existingMatch.setId(matchId);
        existingMatch.setStatus("BITTI"); // Maç zaten bitmiş!


        when(matchRepository.findById(matchId)).thenReturn(Optional.of(existingMatch));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            matchService.finishMatch(matchId, 2, 1);
        });

        assertEquals("Bu maç zaten oynanmış!", exception.getMessage());

        verify(matchRepository, never()).save(any(Match.class));
    }
    @Test
    void testFinishMatch_NegativeScore_ShouldThrowException() {
        Long matchId = 1L;

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            matchService.finishMatch(matchId, -1, 2);
        });

        assertEquals("Skorrrrrr negatif olamaz!", exception.getMessage());

        verify(matchRepository, never()).save(any(Match.class));
    }
}