package com.helderio.ligaao.alert;

import com.helderio.ligaao.common.FuelType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProximityAlertRepository extends JpaRepository<ProximityAlert, UUID> {
  @EntityGraph(attributePaths = "station")
  List<ProximityAlert> findByUserIdOrderByCreatedAtDesc(UUID userId);
  Optional<ProximityAlert> findByUserIdAndStationIdAndFuelType(UUID userId, UUID stationId, FuelType fuelType);
  void deleteByUserIdAndStationIdAndFuelType(UUID userId, UUID stationId, FuelType fuelType);
}
