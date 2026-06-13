package com.helderio.ligaao.manager;

import com.helderio.ligaao.common.RequestStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationManagerRequestRepository extends JpaRepository<StationManagerRequest, UUID> {
  List<StationManagerRequest> findTop10ByUserIdOrderByCreatedAtDesc(UUID userId);
  List<StationManagerRequest> findByStatusOrderByCreatedAtAsc(RequestStatus status);
}
