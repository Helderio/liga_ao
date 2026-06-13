package com.helderio.ligaao.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public class RenderDatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {
  @Override
  public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
    if (environment.containsProperty("DB_URL")) {
      return;
    }
    var databaseUrl = environment.getProperty("DATABASE_URL");
    if (databaseUrl == null || databaseUrl.isBlank()) {
      return;
    }
    if (databaseUrl.startsWith("jdbc:")) {
      var properties = new HashMap<String, Object>();
      properties.put("spring.datasource.url", databaseUrl);
      environment.getPropertySources().addFirst(new MapPropertySource("renderDatabaseUrl", properties));
      return;
    }
    var properties = parseDatabaseUrl(databaseUrl);
    environment.getPropertySources().addFirst(new MapPropertySource("renderDatabaseUrl", properties));
  }

  @Override
  public int getOrder() {
    return Ordered.HIGHEST_PRECEDENCE;
  }

  private HashMap<String, Object> parseDatabaseUrl(String databaseUrl) {
    var uri = URI.create(databaseUrl);
    var portSuffix = uri.getPort() == -1 ? "" : ":" + uri.getPort();
    var jdbcUrl = "jdbc:postgresql://" + uri.getHost() + portSuffix + uri.getPath();
    if (uri.getQuery() != null && !uri.getQuery().isBlank()) {
      jdbcUrl = jdbcUrl + "?" + uri.getQuery();
    }
    var properties = new HashMap<String, Object>();
    properties.put("spring.datasource.url", jdbcUrl);

    var userInfo = uri.getUserInfo();
    if (userInfo != null) {
      var parts = userInfo.split(":", 2);
      properties.put("spring.datasource.username", decode(parts[0]));
      if (parts.length > 1) {
        properties.put("spring.datasource.password", decode(parts[1]));
      }
    }
    return properties;
  }

  private String decode(String value) {
    return URLDecoder.decode(value, StandardCharsets.UTF_8);
  }
}
