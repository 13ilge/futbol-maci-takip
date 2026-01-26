package org.yazilimdogrulama.futbolmacitakip.service;

import org.yazilimdogrulama.futbolmacitakip.entity.Match;
import org.yazilimdogrulama.futbolmacitakip.repository.MatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final StandingsService standingsService;

    public MatchService(MatchRepository matchRepository, StandingsService standingsService) {
        this.matchRepository = matchRepository;
        this.standingsService = standingsService;
    }

    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    public Match createMatch(Match match) {
        match.setStatus("OYNANMADI");
        return matchRepository.save(match);
    }


    @Transactional
    public Match finishMatch(Long matchId, int homeScore, int awayScore) {
        if (homeScore < 0 || awayScore < 0) {
            throw new RuntimeException("Skor negatif olamaz!");
        }
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new RuntimeException("Maç bulunamadı!"));

        if ("BITTI".equals(match.getStatus())) {
            throw new RuntimeException("Bu maç zaten oynanmış!");
        }

        match.setHomeScore(homeScore);
        match.setAwayScore(awayScore);
        match.setStatus("BITTI");


        Match savedMatch = matchRepository.save(match);

        
        standingsService.updateStandingsForMatch(savedMatch);

        return savedMatch;
    }
}