package org.yazilimdogrulama.futbolmacitakip.service;

import org.yazilimdogrulama.futbolmacitakip.entity.League;
import org.yazilimdogrulama.futbolmacitakip.entity.Team;
import org.yazilimdogrulama.futbolmacitakip.repository.LeagueRepository;
import org.yazilimdogrulama.futbolmacitakip.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeagueAndTeamService {

    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;

    public LeagueAndTeamService(LeagueRepository leagueRepository, TeamRepository teamRepository) {
        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
    }


    public League saveLeague(League league) {
        return leagueRepository.save(league);
    }

    public List<League> getAllLeagues() {
        return leagueRepository.findAll();
    }

    public League getLeagueById(Long id) {
        return leagueRepository.findById(id).orElse(null);
    }


    public Team saveTeam(Team team) {
        return teamRepository.save(team);
    }

    public List<Team> getTeamsByLeague(Long leagueId) {
        return teamRepository.findByLeagueId(leagueId);
    }
}