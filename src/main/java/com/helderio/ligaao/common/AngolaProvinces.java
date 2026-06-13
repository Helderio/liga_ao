package com.helderio.ligaao.common;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

public final class AngolaProvinces {
  private static final List<String> PROVINCES = List.of(
      "Bengo",
      "Benguela",
      "Bié",
      "Cabinda",
      "Cuando Cubango",
      "Cuanza Norte",
      "Cuanza Sul",
      "Cunene",
      "Huambo",
      "Huíla",
      "Luanda",
      "Lunda Norte",
      "Lunda Sul",
      "Malanje",
      "Moxico",
      "Namibe",
      "Uíge",
      "Zaire");

  private AngolaProvinces() {}

  public static String normalizeOrThrow(String value) {
    if (value == null || value.isBlank()) {
      return "Luanda";
    }
    var normalizedInput = normalize(value);
    return PROVINCES.stream()
        .filter(province -> normalize(province).equals(normalizedInput))
        .findFirst()
        .orElseThrow(() -> new ApiException(
            org.springframework.http.HttpStatus.BAD_REQUEST,
            "invalid_province",
            "Província inválida."));
  }

  private static String normalize(String value) {
    return Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase(Locale.ROOT);
  }
}
