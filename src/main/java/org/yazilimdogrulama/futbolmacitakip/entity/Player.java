package org.yazilimdogrulama.futbolmacitakip.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "players")
@Data
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String position;

    private int kitNumber;


    @ManyToOne
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;
}