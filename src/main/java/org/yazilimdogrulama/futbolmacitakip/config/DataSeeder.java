package org.yazilimdogrulama.futbolmacitakip.config;

import org.yazilimdogrulama.futbolmacitakip.entity.*;
import org.yazilimdogrulama.futbolmacitakip.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final StadiumRepository stadiumRepository;
    private final MatchRepository matchRepository;
    private final StandingsRepository standingsRepository;

    public DataSeeder(LeagueRepository leagueRepository,
                      TeamRepository teamRepository,
                      StadiumRepository stadiumRepository,
                      MatchRepository matchRepository,
                      StandingsRepository standingsRepository) {
        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
        this.stadiumRepository = stadiumRepository;
        this.matchRepository = matchRepository;
        this.standingsRepository = standingsRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Eğer veritabanı boşsa (Lig yoksa) çalıştır
        if (leagueRepository.count() == 0) {
            System.out.println("--- Veritabanı hazırlanıyor... ---");

            // 1. Lig
            League superLig = new League();
            superLig.setName("Trendyol Süper Lig");
            superLig.setCountry("Türkiye");
            superLig.setSeason("2023-2024");
            leagueRepository.save(superLig);

            // 2. Stadyumlar
            Stadium ramspark = createStadium("Rams Park", "İstanbul", 52000);
            Stadium ulker = createStadium("Ülker Stadyumu", "İstanbul", 50000);
            Stadium tupras = createStadium("Tüpraş Stadyumu", "İstanbul", 42000);

            // 3. Takımlar
            Team gs = createTeam("Galatasaray", 1905, superLig, ramspark);
            Team fb = createTeam("Fenerbahçe", 1907, superLig, ulker);
            Team bjk = createTeam("Beşiktaş", 1903, superLig, tupras);
            Team ts = createTeam("Trabzonspor", 1967, superLig, null);

            // 4. BAŞLANGIÇ PUAN DURUMU (Hepsi 0 Puan)
            // Bunu yapmazsak anasayfa boş gelir!
            createInitialStanding(gs, superLig);
            createInitialStanding(fb, superLig);
            createInitialStanding(bjk, superLig);
            createInitialStanding(ts, superLig);

            // 5. FİKSTÜR (MAÇLAR)
            // Bunu yapmazsak maçlar sayfası boş gelir!
            createMatch(gs, fb, superLig, ramspark);   // Derbi
            createMatch(bjk, ts, superLig, tupras);    // Diğer maç
            createMatch(fb, bjk, superLig, ulker);     // Başka bir hafta

            System.out.println("--- Tüm veriler (Maçlar ve Puanlar) yüklendi! ---");
        }
    }

    // YARDIMCI METOTLAR
    private Stadium createStadium(String name, String city, int capacity) {
        Stadium s = new Stadium();
        s.setName(name); s.setCity(city); s.setCapacity(capacity);
        return stadiumRepository.save(s);
    }

    private Team createTeam(String name, int year, League league, Stadium stadium) {
        Team t = new Team();
        t.setName(name); t.setFoundedYear(year); t.setLeague(league); t.setStadium(stadium);
        return teamRepository.save(t);
    }

    private void createInitialStanding(Team team, League league) {
        Standings s = new Standings();
        s.setTeam(team);
        s.setLeague(league);
        s.setPlayedGames(0); s.setWon(0); s.setDrawn(0); s.setLost(0);
        s.setGoalsFor(0); s.setGoalsAgainst(0); s.setPoints(0);
        standingsRepository.save(s);
    }

    private void createMatch(Team home, Team away, League league, Stadium stadium) {
        Match m = new Match();
        m.setHomeTeam(home);
        m.setAwayTeam(away);
        m.setLeague(league);
        m.setStadium(stadium);
        m.setMatchDate(LocalDateTime.now().plusDays(7)); // 1 hafta sonra
        m.setStatus("OYNANMADI"); // Kritik nokta burası!
        m.setHomeScore(0);
        m.setAwayScore(0);
        matchRepository.save(m);
    }
}