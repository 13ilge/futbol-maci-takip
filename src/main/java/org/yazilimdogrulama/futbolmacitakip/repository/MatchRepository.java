package org.yazilimdogrulama.futbolmacitakip.repository;

import org.yazilimdogrulama.futbolmacitakip.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    // Oynanmamış maçları getir
    List<Match> findByStatus(String status);

    // Belirli bir stadyumdaki maçlar
    List<Match> findByStadiumId(Long stadiumId);
}