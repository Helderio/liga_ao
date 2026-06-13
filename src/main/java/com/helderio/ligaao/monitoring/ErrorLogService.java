package com.helderio.ligaao.monitoring;

import com.helderio.ligaao.auth.CurrentUser;
import com.helderio.ligaao.auth.TokenHashing;
import com.helderio.ligaao.common.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ErrorLogService {
  private final ServerErrorLogRepository logs;

  public ErrorLogService(ServerErrorLogRepository logs) {
    this.logs = logs;
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void log(Throwable exception, HttpServletRequest request) {
    var log = new ServerErrorLog();
    log.setFunctionName(request.getMethod() + " " + request.getRequestURI());
    log.setErrorMessage(exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage());
    if (exception instanceof ApiException apiException) {
      log.setErrorCode(apiException.code());
    } else {
      log.setErrorCode(exception.getClass().getSimpleName());
    }
    CurrentUser.id().ifPresent(log::setUserId);
    var deviceId = request.getHeader("X-Device-Id");
    if (deviceId != null && !deviceId.isBlank()) {
      log.setDeviceIdHash(TokenHashing.sha256(deviceId));
    }
    log.setContext(context(request));
    logs.save(log);
  }

  private Map<String, Object> context(HttpServletRequest request) {
    var context = new LinkedHashMap<String, Object>();
    context.put("method", request.getMethod());
    context.put("path", request.getRequestURI());
    if (request.getQueryString() != null) {
      context.put("query", request.getQueryString());
    }
    context.put("remoteAddr", request.getRemoteAddr());
    return context;
  }
}
