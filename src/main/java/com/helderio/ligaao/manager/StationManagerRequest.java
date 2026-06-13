package com.helderio.ligaao.manager;

import com.helderio.ligaao.common.RequestStatus;
import com.helderio.ligaao.station.Station;
import com.helderio.ligaao.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "station_manager_requests")
public class StationManagerRequest {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id")
  private AppUser user;
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "station_id")
  private Station station;
  @Column(name = "station_name_hint")
  private String stationNameHint;
  @Column(name = "full_name", nullable = false)
  private String fullName;
  @Column(nullable = false)
  private String phone;
  private String proof;
  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(nullable = false, columnDefinition = "request_status")
  private RequestStatus status = RequestStatus.pending;
  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private Instant createdAt;

  public UUID getId() { return id; }
  public AppUser getUser() { return user; }
  public void setUser(AppUser user) { this.user = user; }
  public Station getStation() { return station; }
  public void setStation(Station station) { this.station = station; }
  public String getStationNameHint() { return stationNameHint; }
  public void setStationNameHint(String stationNameHint) { this.stationNameHint = stationNameHint; }
  public String getFullName() { return fullName; }
  public void setFullName(String fullName) { this.fullName = fullName; }
  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; }
  public String getProof() { return proof; }
  public void setProof(String proof) { this.proof = proof; }
  public RequestStatus getStatus() { return status; }
  public void setStatus(RequestStatus status) { this.status = status; }
  public Instant getCreatedAt() { return createdAt; }
}
