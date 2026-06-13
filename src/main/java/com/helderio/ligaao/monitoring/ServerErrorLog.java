package com.helderio.ligaao.monitoring;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "server_error_logs")
public class ServerErrorLog {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  @Column(name = "function_name", nullable = false)
  private String functionName;
  @Column(name = "error_message", nullable = false)
  private String errorMessage;
  @Column(name = "error_code")
  private String errorCode;
  @Column(name = "user_id")
  private UUID userId;
  @Column(name = "device_id_hash")
  private String deviceIdHash;
  @Column(columnDefinition = "jsonb")
  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> context;
  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private Instant createdAt;

  public UUID getId() { return id; }
  public String getFunctionName() { return functionName; }
  public void setFunctionName(String functionName) { this.functionName = functionName; }
  public String getErrorMessage() { return errorMessage; }
  public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
  public String getErrorCode() { return errorCode; }
  public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
  public UUID getUserId() { return userId; }
  public void setUserId(UUID userId) { this.userId = userId; }
  public String getDeviceIdHash() { return deviceIdHash; }
  public void setDeviceIdHash(String deviceIdHash) { this.deviceIdHash = deviceIdHash; }
  public Map<String, Object> getContext() { return context; }
  public void setContext(Map<String, Object> context) { this.context = context; }
  public Instant getCreatedAt() { return createdAt; }
}
