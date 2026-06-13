package com.helderio.ligaao.manager;

import com.helderio.ligaao.common.ManagerRole;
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
@Table(name = "station_managers")
public class StationManager {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id")
  private AppUser user;
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "station_id")
  private Station station;
  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(nullable = false, columnDefinition = "manager_role")
  private ManagerRole role = ManagerRole.staff;
  @Column(name = "verified_at", nullable = false, insertable = false, updatable = false)
  private Instant verifiedAt;
  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private Instant createdAt;

  public UUID getId() { return id; }
  public AppUser getUser() { return user; }
  public void setUser(AppUser user) { this.user = user; }
  public Station getStation() { return station; }
  public void setStation(Station station) { this.station = station; }
  public ManagerRole getRole() { return role; }
  public void setRole(ManagerRole role) { this.role = role; }
  public Instant getVerifiedAt() { return verifiedAt; }
  public Instant getCreatedAt() { return createdAt; }
}
