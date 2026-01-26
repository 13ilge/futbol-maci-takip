package org.yazilimdogrulama.futbolmacitakip.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yazilimdogrulama.futbolmacitakip.entity.League;
import org.yazilimdogrulama.futbolmacitakip.entity.Match;
import org.yazilimdogrulama.futbolmacitakip.entity.Standings;
import org.yazilimdogrulama.futbolmacitakip.entity.Team;
import org.yazilimdogrulama.futbolmacitakip.repository.StandingsRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StandingsServiceTest {

    @Mock
    private StandingsRepository standingsRepository;

    @InjectMocks // enjekte
    private StandingsService standingsService;

    @Test
    void testHomeTeamWins_ShouldAddThreePoints() {

        League league = new League(); league.setId(1L);
        Team homeTeam = new Team(); homeTeam.setId(10L);
        Team awayTeam = new Team(); awayTeam.setId(20L);

        Match match = new Match();
        match.setLeague(league);
        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);
        match.setHomeScore(2);
        match.setAwayScore(1);


        when(standingsRepository.findByLeagueIdAndTeamId(anyLong(), anyLong()))
                .thenReturn(Optional.empty());


        standingsService.updateStandingsForMatch(match);

        verify(standingsRepository, times(2)).save(any(Standings.class));
    }

    @Test
    void testDraw_ShouldAddOnePointToBoth() {
        League league = new League(); league.setId(1L);
        Team teamA = new Team(); teamA.setId(100L);

        Standings existingStandings = new Standings();
        existingStandings.setTeam(teamA);
        existingStandings.setPoints(10);
        existingStandings.setPlayedGames(5);

        when(standingsRepository.findByLeagueIdAndTeamId(1L, 100L))
                .thenReturn(Optional.of(existingStandings));


        Match match = new Match();
        match.setLeague(league);
        match.setHomeTeam(teamA);
        match.setAwayTeam(new Team());
        match.setHomeScore(1);
        match.setAwayScore(1);

        standingsService.updateStandingsForMatch(match);


        assertEquals(11, existingStandings.getPoints());
        assertEquals(6, existingStandings.getPlayedGames());
    }
    @Test
    void testAwayTeamWins_HomeTeamShouldGetZeroPointsAndGoalsAgainst() {
        League league = new League(); league.setId(1L);
        Team homeTeam = new Team(); homeTeam.setId(10L);


        Standings homeStandings = new Standings();
        homeStandings.setTeam(homeTeam);
        homeStandings.setPoints(0);
        homeStandings.setGoalsAgainst(0);
        homeStandings.setLost(0);

        when(standingsRepository.findByLeagueIdAndTeamId(1L, 10L))
                .thenReturn(Optional.of(homeStandings));


        Match match = new Match();
        match.setLeague(league);
        match.setHomeTeam(homeTeam);
        match.setAwayTeam(new Team());
        match.setHomeScore(0);
        match.setAwayScore(3);

        standingsService.updateStandingsForMatch(match);


        assertEquals(0, homeStandings.getPoints());
        assertEquals(1, homeStandings.getLost());
        assertEquals(3, homeStandings.getGoalsAgainst());
    }
}