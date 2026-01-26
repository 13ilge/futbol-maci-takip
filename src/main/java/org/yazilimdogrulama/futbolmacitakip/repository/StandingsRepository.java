package org.yazilimdogrulama.futbolmacitakip.repository;

import org.yazilimdogrulama.futbolmacitakip.entity.Standings;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface StandingsRepository extends JpaRepository<Standings, Long> {


    // Optional kullanıyoruz ki null gelirse yönetebilelim
    Optional<Standings> findByLeagueIdAndTeamId(Long leagueId, Long teamId);

    List<Standings> findByLeagueIdOrderByPointsDescGoalsForDesc(Long leagueId);
}