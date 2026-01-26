package org.yazilimdogrulama.futbolmacitakip.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "standings")
@Data
public class Standings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "league_id", nullable = false)
    private League league;

    @ManyToOne
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    private int playedGames; // Oynanan maç
    private int won;  // Galibiyet
    private int drawn; // Beraberlik
    private int lost; // Mağlubiyet

    private int goalsFor; // Atılan Gol
    private int goalsAgainst; // Yenilen Gol
    private int points; // Puan
}