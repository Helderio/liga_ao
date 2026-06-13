package com.helderio.ligaao.report;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReportRepository extends JpaRepository<Report, UUID> {
  List<Report> findTop30ByStationIdOrderByCreatedAtDesc(UUID stationId);

  @Query(value = """
      SELECT station_id AS "stationId",
             fuel_type AS "fuelType",
             status,
             price_kz AS "priceKz",
             queue_minutes AS "queueMinutes",
             source,
             reported_at AS "reportedAt"
      FROM station_status_latest
      """, nativeQuery = true)
  List<LatestStatusRow> findLatestStatuses();

  interface LatestStatusRow {
    UUID getStationId();
    String getFuelType();
    String getStatus();
    Integer getPriceKz();
    Integer getQueueMinutes();
    String getSource();
    Instant getReportedAt();
  }
}
