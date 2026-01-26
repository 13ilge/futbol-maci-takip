package org.yazilimdogrulama.futbolmacitakip.controller;

import org.yazilimdogrulama.futbolmacitakip.entity.League;
import org.yazilimdogrulama.futbolmacitakip.repository.LeagueRepository;
import org.yazilimdogrulama.futbolmacitakip.service.MatchService;
import org.yazilimdogrulama.futbolmacitakip.service.StandingsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class WebController {

    private final StandingsService standingsService;
    private final MatchService matchService;
    private final LeagueRepository leagueRepository; // YENİ EKLENDİ

    public WebController(StandingsService standingsService,
                         MatchService matchService,
                         LeagueRepository leagueRepository) {
        this.standingsService = standingsService;
        this.matchService = matchService;
        this.leagueRepository = leagueRepository;
    }

    // ANASAYFA: Puan Durumunu Gösterir
    @GetMapping("/")
    public String index(Model model) {
        // ID=1 DEMİYORUZ! Mevcut ilk ligi buluyoruz.
        List<League> leagues = leagueRepository.findAll();

        if (!leagues.isEmpty()) {
            // İlk ligin ID'si neyse (1, 50, 100 fark etmez) onu kullan
            Long leagueId = leagues.get(0).getId();
            model.addAttribute("standings", standingsService.getStandingsByLeague(leagueId));
        } else {
            // Lig yoksa boş liste gönder (Hata vermesin)
            model.addAttribute("standings", List.of());
        }

        return "index";
    }

    // MAÇLAR SAYFASI
    @GetMapping("/matches")
    public String matches(Model model) {
        model.addAttribute("matches", matchService.getAllMatches());
        return "matches";
    }

    // SKOR GÜNCELLEME
    @PostMapping("/matches/update")
    public String updateScore(@RequestParam Long matchId,
                              @RequestParam int homeScore,
                              @RequestParam int awayScore) {
        try {
            matchService.finishMatch(matchId, homeScore, awayScore);
        } catch (Exception e) {
            System.out.println("Hata: " + e.getMessage());
        }
        return "redirect:/matches";
    }
}