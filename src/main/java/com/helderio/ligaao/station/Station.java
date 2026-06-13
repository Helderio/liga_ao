package com.helderio.ligaao.station;

import com.helderio.ligaao.common.StationApproval;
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
@Table(name = "stations")
public class Station {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  @Column(nullable = false)
  private String name;
  private String brand;
  private String address;
  @Column(nullable = false)
  private String province = "Luanda";
  @Column(nullable = false)
  private double lat;
  @Column(nullable = false)
  private double lng;
  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(nullable = false, columnDefinition = "station_approval")
  private StationApproval status = StationApproval.pending;
  @Column(name = "confirmations_count", nullable = false)
  private int confirmationsCount;
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "submitted_by_user_id")
  private AppUser submittedByUser;
  @Column(name = "submitted_by_device_id")
  private String submittedByDeviceId;
  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private Instant createdAt;

  public UUID getId() { return id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getBrand() { return brand; }
  public void setBrand(String brand) { this.brand = brand; }
  public String getAddress() { return address; }
  public void setAddress(String address) { this.address = address; }
  public String getProvince() { return province; }
  public void setProvince(String province) { this.province = province; }
  public double getLat() { return lat; }
  public void setLat(double lat) { this.lat = lat; }
  public double getLng() { return lng; }
  public void setLng(double lng) { this.lng = lng; }
  public StationApproval getStatus() { return status; }
  public void setStatus(StationApproval status) { this.status = status; }
  public int getConfirmationsCount() { return confirmationsCount; }
  public void setConfirmationsCount(int confirmationsCount) { this.confirmationsCount = confirmationsCount; }
  public AppUser getSubmittedByUser() { return submittedByUser; }
  public void setSubmittedByUser(AppUser submittedByUser) { this.submittedByUser = submittedByUser; }
  public String getSubmittedByDeviceId() { return submittedByDeviceId; }
  public void setSubmittedByDeviceId(String submittedByDeviceId) { this.submittedByDeviceId = submittedByDeviceId; }
  public Instant getCreatedAt() { return createdAt; }
}
