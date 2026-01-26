package org.yazilimdogrulama.futbolmacitakip.system;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.yazilimdogrulama.futbolmacitakip.entity.League;
import org.yazilimdogrulama.futbolmacitakip.entity.Match;
import org.yazilimdogrulama.futbolmacitakip.entity.Standings;
import org.yazilimdogrulama.futbolmacitakip.entity.Team;
import org.yazilimdogrulama.futbolmacitakip.repository.LeagueRepository;
import org.yazilimdogrulama.futbolmacitakip.repository.MatchRepository;
import org.yazilimdogrulama.futbolmacitakip.repository.StandingsRepository;
import org.yazilimdogrulama.futbolmacitakip.repository.TeamRepository;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class SeleniumSystemTest {

    @Autowired private LeagueRepository leagueRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private MatchRepository matchRepository;
    @Autowired private StandingsRepository standingsRepository;

    private WebDriver driver;
    private final String BASE_URL = "http://localhost:9090";

    @BeforeEach
    void setup() {
        matchRepository.deleteAll();
        standingsRepository.deleteAll();
        teamRepository.deleteAll();
        leagueRepository.deleteAll();

        createTestData();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
        driver.manage().window().maximize();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void createTestData() {
        League league = new League();
        league.setName("Süper Lig");
        leagueRepository.saveAndFlush(league);

        Team gs = new Team(); gs.setName("Galatasaray"); gs.setLeague(league);
        teamRepository.saveAndFlush(gs);

        Team fb = new Team(); fb.setName("Fenerbahçe"); fb.setLeague(league);
        teamRepository.saveAndFlush(fb);

        createStanding(gs, league);
        createStanding(fb, league);

        Match match = new Match();
        match.setLeague(league);
        match.setHomeTeam(gs);
        match.setAwayTeam(fb);
        match.setStatus("OYNANMADI");
        match.setMatchDate(LocalDateTime.now());
        match.setHomeScore(0);
        match.setAwayScore(0);
        matchRepository.saveAndFlush(match);
    }

    private void createStanding(Team t, League l) {
        Standings s = new Standings();
        s.setTeam(t); s.setLeague(l);
        s.setPoints(0); s.setPlayedGames(0);
        s.setWon(0); s.setDrawn(0); s.setLost(0);
        s.setGoalsFor(0); s.setGoalsAgainst(0);
        standingsRepository.saveAndFlush(s);
    }

    @Test
    void testUpdateMatchScore() throws InterruptedException {
        driver.get(BASE_URL + "/matches");

        WebElement homeInput = driver.findElement(By.id("homeScore-Galatasaray"));
        WebElement awayInput = driver.findElement(By.id("awayScore-Galatasaray"));
        WebElement submitBtn = driver.findElement(By.id("btn-Galatasaray"));

        homeInput.clear(); homeInput.sendKeys("1");
        awayInput.clear(); awayInput.sendKeys("3");

        Thread.sleep(1000);
        submitBtn.click();

        boolean isScoreVisible = driver.getPageSource().contains("1") &&
                driver.getPageSource().contains("3");
        assertTrue(isScoreVisible, "Skor güncellenmedi!");
    }

    @Test
    void testPointsUpdateAfterMatch() {
        driver.get(BASE_URL + "/matches");
        driver.findElement(By.id("homeScore-Galatasaray")).sendKeys("1");
        driver.findElement(By.id("awayScore-Galatasaray")).sendKeys("3");
        driver.findElement(By.id("btn-Galatasaray")).click();

        driver.get(BASE_URL + "/");

        WebElement fbPoints = driver.findElement(By.id("points-Fenerbahçe"));

        assertEquals("3", fbPoints.getText(), "Fenerbahçe kazandı ama puanı artmadı!");
    }

    @Test
    void testNavigation() {
        driver.get(BASE_URL + "/");
        driver.findElement(By.id("goToMatchesBtn")).click();
        assertTrue(driver.getCurrentUrl().contains("/matches"));
    }
}