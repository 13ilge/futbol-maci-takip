package org.yazilimdogrulama.futbolmacitakip.repository;

import org.yazilimdogrulama.futbolmacitakip.entity.MatchEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MatchEventRepository extends JpaRepository<MatchEvent, Long> {

    List<MatchEvent> findByMatchId(Long matchId);
}