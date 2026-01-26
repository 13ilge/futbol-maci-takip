package org.yazilimdogrulama.futbolmacitakip.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "match_events")
@Data
public class MatchEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int minute; // Dakika 85

    // Olay Tipi: GOL, SARI_KART, KIRMIZI_KART
    @Column(nullable = false)
    private String type;

    @ManyToOne
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne
    @JoinColumn(name = "player_id")
    private Player player; // Olayı gerçekleştiren oyuncu
}