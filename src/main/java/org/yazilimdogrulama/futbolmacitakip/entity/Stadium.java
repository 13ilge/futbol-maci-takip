package org.yazilimdogrulama.futbolmacitakip.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "stadiums")
@Data
public class Stadium {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private int capacity;

    private String city;
}