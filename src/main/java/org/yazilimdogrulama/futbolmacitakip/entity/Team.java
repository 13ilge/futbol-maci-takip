package org.yazilimdogrulama.futbolmacitakip.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Table(name = "teams")
@Data
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private int foundedYear;


    @ManyToOne
    @JoinColumn(name = "league_id", nullable = false)
    private League league;


    @ManyToOne
    @JoinColumn(name = "stadium_id")
    private Stadium stadium;


}