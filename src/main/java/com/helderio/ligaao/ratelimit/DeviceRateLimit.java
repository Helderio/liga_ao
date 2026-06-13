package com.helderio.ligaao.ratelimit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "device_rate_limits")
public class DeviceRateLimit {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  @Column(name = "rate_limit_key", nullable = false)
  private String rateLimitKey;
  @Column(name = "key_type", nullable = false)
  private String keyType = "device";
  @Column(nullable = false)
  private String action;
  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private Instant createdAt;

  public UUID getId() { return id; }
  public String getRateLimitKey() { return rateLimitKey; }
  public void setRateLimitKey(String rateLimitKey) { this.rateLimitKey = rateLimitKey; }
  public String getKeyType() { return keyType; }
  public void setKeyType(String keyType) { this.keyType = keyType; }
  public String getAction() { return action; }
  public void setAction(String action) { this.action = action; }
  public Instant getCreatedAt() { return createdAt; }
}
