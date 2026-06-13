package com.helderio.ligaao.report;

import com.helderio.ligaao.common.FuelType;
import com.helderio.ligaao.common.ReportSource;
import com.helderio.ligaao.common.StationStockStatus;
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
@Table(name = "reports")
public class Report {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "station_id")
  private Station station;
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private AppUser user;
  @Column(name = "device_id")
  private String deviceId;
  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(name = "fuel_type", nullable = false, columnDefinition = "fuel_type")
  private FuelType fuelType;
  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(nullable = false, columnDefinition = "station_stock_status")
  private StationStockStatus status;
  @Column(name = "price_kz")
  private Integer priceKz;
  @Column(name = "queue_minutes")
  private Integer queueMinutes;
  private String note;
  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(nullable = false, columnDefinition = "report_source")
  private ReportSource source = ReportSource.community;
  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private Instant createdAt;

  public UUID getId() { return id; }
  public Station getStation() { return station; }
  public void setStation(Station station) { this.station = station; }
  public AppUser getUser() { return user; }
  public void setUser(AppUser user) { this.user = user; }
  public String getDeviceId() { return deviceId; }
  public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
  public FuelType getFuelType() { return fuelType; }
  public void setFuelType(FuelType fuelType) { this.fuelType = fuelType; }
  public StationStockStatus getStatus() { return status; }
  public void setStatus(StationStockStatus status) { this.status = status; }
  public Integer getPriceKz() { return priceKz; }
  public void setPriceKz(Integer priceKz) { this.priceKz = priceKz; }
  public Integer getQueueMinutes() { return queueMinutes; }
  public void setQueueMinutes(Integer queueMinutes) { this.queueMinutes = queueMinutes; }
  public String getNote() { return note; }
  public void setNote(String note) { this.note = note; }
  public ReportSource getSource() { return source; }
  public void setSource(ReportSource source) { this.source = source; }
  public Instant getCreatedAt() { return createdAt; }
}
