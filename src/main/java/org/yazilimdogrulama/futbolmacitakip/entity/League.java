package org.yazilimdogrulama.futbolmacitakip.entity;


import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Table(name = "leagues")
@Data
public class League {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String country;

    private String season;


    @OneToMany(mappedBy = "league", cascade = CascadeType.ALL)
    private List<Team> teams;
}