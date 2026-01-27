package org.yazilimdogrulama.futbolmacitakip.integration;

import org.yazilimdogrulama.futbolmacitakip.entity.League;
import org.yazilimdogrulama.futbolmacitakip.entity.Match;
import org.yazilimdogrulama.futbolmacitakip.entity.Team;
import org.yazilimdogrulama.futbolmacitakip.repository.LeagueRepository;
import org.yazilimdogrulama.futbolmacitakip.repository.MatchRepository;
import org.yazilimdogrulama.futbolmacitakip.repository.TeamRepository;
import org.yazilimdogrulama.futbolmacitakip.service.MatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional  // verileri geri alır
class MatchIntegrationTest {

    @Autowired
    private MatchService matchService;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private LeagueRepository leagueRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Test
    void testCreateAndRetrieveMatchFlow() {

        League league = new League();
        league.setName("Entegrasyon Ligi");
        leagueRepository.save(league);

        Team home = new Team();
        home.setName("Entegrasyon Spor");
        home.setLeague(league);
        teamRepository.save(home);

        Team away = new Team();
        away.setName("Test Spor");
        away.setLeague(league);
        teamRepository.save(away);

        Match newMatch = new Match();
        newMatch.setHomeTeam(home);
        newMatch.setAwayTeam(away);
        newMatch.setLeague(league);
        newMatch.setMatchDate(LocalDateTime.now());

        matchService.createMatch(newMatch); // Servis -> Repository -> DB akışı

        List<Match> matches = matchService.getAllMatches();

        boolean matchFound = matches.stream()
                .anyMatch(m -> m.getHomeTeam().getName().equals("Entegrasyon Spor"));

        assertTrue(matchFound, "Veritabanınaaaaaaa eklenen maç bulunamadı!");
    }
}