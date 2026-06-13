package com.helderio.ligaao.monitoring;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ServerErrorLogRepository extends JpaRepository<ServerErrorLog, UUID> {
  List<ServerErrorLog> findByOrderByCreatedAtDesc(Pageable pageable);
  long countByCreatedAtAfter(Instant after);

  @Modifying
  @Query("delete from ServerErrorLog l where l.createdAt < :before")
  int deleteByCreatedAtBefore(Instant before);


  @Query("""
      select l.functionName as functionName, count(l) as total
      from ServerErrorLog l
      where l.createdAt > :after
      group by l.functionName
      order by count(l) desc
      """)
  List<FunctionErrorCount> countByFunctionSince(Instant after);

  @Query("""
      select l.deviceIdHash as deviceIdHash, count(l) as total
      from ServerErrorLog l
      where l.createdAt > :after and l.deviceIdHash is not null
      group by l.deviceIdHash
      order by count(l) desc
      """)
  List<DeviceErrorCount> topDevicesSince(Instant after, Pageable pageable);

  interface FunctionErrorCount {
    String getFunctionName();
    long getTotal();
  }

  interface DeviceErrorCount {
    String getDeviceIdHash();
    long getTotal();
  }
}
