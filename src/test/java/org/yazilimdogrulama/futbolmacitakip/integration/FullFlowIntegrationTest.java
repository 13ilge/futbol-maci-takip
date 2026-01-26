package org.yazilimdogrulama.futbolmacitakip.integration;

import org.yazilimdogrulama.futbolmacitakip.entity.*;
import org.yazilimdogrulama.futbolmacitakip.repository.*;
import org.yazilimdogrulama.futbolmacitakip.service.MatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class FullFlowIntegrationTest {

    @Autowired private MatchService matchService;
    @Autowired private MatchRepository matchRepository;
    @Autowired private LeagueRepository leagueRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private StandingsRepository standingsRepository;

    @Test
    void testFinishMatch_UpdatesStandingsInDatabase() {
        League league = new League(); league.setName("Pro Ligi");
        leagueRepository.save(league);

        Team gs = teamRepository.save(createTeam("GS", league));
        Team fb = teamRepository.save(createTeam("FB", league));

        Match match = new Match();
        match.setLeague(league);
        match.setHomeTeam(gs);
        match.setAwayTeam(fb);
        match.setMatchDate(LocalDateTime.now());
        match.setStatus("OYNANMADI");
        match = matchRepository.save(match);

        matchService.finishMatch(match.getId(), 2, 1);

        Match updatedMatch = matchRepository.findById(match.getId()).get();
        assertEquals("BITTI", updatedMatch.getStatus());
        assertEquals(2, updatedMatch.getHomeScore());

        Optional<Standings> gsStandings = standingsRepository.findByLeagueIdAndTeamId(league.getId(), gs.getId());
        assertTrue(gsStandings.isPresent());
        assertEquals(3, gsStandings.get().getPoints()); // Kazandığı için 3 puan
        assertEquals(2, gsStandings.get().getGoalsFor()); // 2 gol attı

        Optional<Standings> fbStandings = standingsRepository.findByLeagueIdAndTeamId(league.getId(), fb.getId());
        assertTrue(fbStandings.isPresent());
        assertEquals(0, fbStandings.get().getPoints()); // Kaybetti
        assertEquals(1, fbStandings.get().getGoalsFor()); // 1 gol attı
    }

    private Team createTeam(String name, League league) {
        Team t = new Team(); t.setName(name); t.setLeague(league);
        return t;
    }
}