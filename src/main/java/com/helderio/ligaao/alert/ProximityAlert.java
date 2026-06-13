package com.helderio.ligaao.alert;

import com.helderio.ligaao.common.FuelType;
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
@Table(name = "proximity_alerts")
public class ProximityAlert {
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
  @Column(name = "fuel_type", nullable = false, columnDefinition = "fuel_type")
  private FuelType fuelType;
  @Column(nullable = false)
  private boolean active = true;
  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private Instant createdAt;

  public UUID getId() { return id; }
  public AppUser getUser() { return user; }
  public void setUser(AppUser user) { this.user = user; }
  public Station getStation() { return station; }
  public void setStation(Station station) { this.station = station; }
  public FuelType getFuelType() { return fuelType; }
  public void setFuelType(FuelType fuelType) { this.fuelType = fuelType; }
  public boolean isActive() { return active; }
  public void setActive(boolean active) { this.active = active; }
  public Instant getCreatedAt() { return createdAt; }
}
