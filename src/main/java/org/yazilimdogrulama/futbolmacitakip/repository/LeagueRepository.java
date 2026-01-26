package org.yazilimdogrulama.futbolmacitakip.repository;

import org.yazilimdogrulama.futbolmacitakip.entity.League;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeagueRepository extends JpaRepository<League, Long> {

    League findByName(String name);
}