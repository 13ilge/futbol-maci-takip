package org.yazilimdogrulama.futbolmacitakip.service;

import org.yazilimdogrulama.futbolmacitakip.entity.League;
import org.yazilimdogrulama.futbolmacitakip.entity.Match;
import org.yazilimdogrulama.futbolmacitakip.entity.Standings;
import org.yazilimdogrulama.futbolmacitakip.entity.Team;
import org.yazilimdogrulama.futbolmacitakip.repository.StandingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StandingsService {

    private final StandingsRepository standingsRepository;

    public StandingsService(StandingsRepository standingsRepository) {
        this.standingsRepository = standingsRepository;
    }

    // Lige göre puan tablosu
    public List<Standings> getStandingsByLeague(Long leagueId) {
        return standingsRepository.findByLeagueIdOrderByPointsDescGoalsForDesc(leagueId);
    }

    // Maç bittiğinde her iki takımın da puan durumunu güncelle
    @Transactional
    public void updateStandingsForMatch(Match match) {
        // Ev sahibi için
        updateTeamStanding(match.getHomeTeam(), match.getLeague(),
                match.getHomeScore(), match.getAwayScore());

        // Deplasman için
        updateTeamStanding(match.getAwayTeam(), match.getLeague(),
                match.getAwayScore(), match.getHomeScore());
    }

    private void updateTeamStanding(Team team, League league, int goalsFor, int goalsAgainst) {
        // O takımın o ligdeki kaydını bul
        Standings standings = standingsRepository.findByLeagueIdAndTeamId(league.getId(), team.getId())
                .orElse(new Standings());

        if (standings.getTeam() == null) {
            standings.setTeam(team);
            standings.setLeague(league);
        }


        standings.setPlayedGames(standings.getPlayedGames() + 1);
        standings.setGoalsFor(standings.getGoalsFor() + goalsFor);
        standings.setGoalsAgainst(standings.getGoalsAgainst() + goalsAgainst);

        // Puanlama Mantığı
        if (goalsFor > goalsAgainst) {
            standings.setWon(standings.getWon() + 1);
            standings.setPoints(standings.getPoints() + 3);
        } else if (goalsFor == goalsAgainst) {
            standings.setDrawn(standings.getDrawn() + 1);
            standings.setPoints(standings.getPoints() + 1);
        } else {
            standings.setLost(standings.getLost() + 1);
        }

        standingsRepository.save(standings);
    }
}