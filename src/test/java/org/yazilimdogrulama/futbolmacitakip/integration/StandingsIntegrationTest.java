package org.yazilimdogrulama.futbolmacitakip.integration;

import org.yazilimdogrulama.futbolmacitakip.entity.League;
import org.yazilimdogrulama.futbolmacitakip.entity.Standings;
import org.yazilimdogrulama.futbolmacitakip.entity.Team;
import org.yazilimdogrulama.futbolmacitakip.repository.LeagueRepository;
import org.yazilimdogrulama.futbolmacitakip.repository.StandingsRepository;
import org.yazilimdogrulama.futbolmacitakip.repository.TeamRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional // Test bitince veritabanını temizle
class StandingsIntegrationTest {

    @Autowired
    private StandingsRepository standingsRepository;

    @Autowired
    private LeagueRepository leagueRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Test
    void testStandingsSorting_ShouldReturnLeaderFirst() {
        // 1. HAZIRLIK: Ortamı Kur
        League league = new League();
        league.setName("Test Ligi");
        leagueRepository.save(league);

        Team teamA = createTeam("Takım A", league);
        Team teamB = createTeam("Takım B", league);
        Team teamC = createTeam("Takım C", league);


        createStanding(teamC, league, 5, 2);
        createStanding(teamA, league, 10, 20);
        createStanding(teamB, league, 5, 10);


        List<Standings> result = standingsRepository.findByLeagueIdOrderByPointsDescGoalsForDesc(league.getId());

        assertEquals(3, result.size());

        assertEquals("Takım A", result.get(0).getTeam().getName());

        assertEquals("Takım B", result.get(1).getTeam().getName());

        assertEquals("Takım C", result.get(2).getTeam().getName());
    }

    // Yardımcı Metotlar
    private Team createTeam(String name, League league) {
        Team t = new Team();
        t.setName(name);
        t.setLeague(league);
        return teamRepository.save(t);
    }

    private void createStanding(Team team, League league, int points, int goalsFor) {
        Standings s = new Standings();
        s.setTeam(team);
        s.setLeague(league);
        s.setPoints(points);
        s.setGoalsFor(goalsFor);
        s.setPlayedGames(5);
        standingsRepository.save(s);
    }
}