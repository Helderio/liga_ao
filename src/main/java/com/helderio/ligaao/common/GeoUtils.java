package com.helderio.ligaao.common;

public final class GeoUtils {
  private GeoUtils() {}

  public static boolean isInsideAngola(double lat, double lng) {
    return lat >= -18.5 && lat <= -4.0 && lng >= 11.0 && lng <= 24.5;
  }
}
