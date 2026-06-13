package com.helderio.ligaao.manager;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationManagerRepository extends JpaRepository<StationManager, UUID> {
  boolean existsByUserIdAndStationId(UUID userId, UUID stationId);
  @EntityGraph(attributePaths = "station")
  List<StationManager> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
