package com.helderio.ligaao.report;

import com.helderio.ligaao.report.ReportDtos.ReportDto;

public final class ReportMapper {
  private ReportMapper() {}

  public static ReportDto toDto(Report report) {
    var userId = report.getUser() == null ? null : report.getUser().getId();
    return new ReportDto(report.getId(), report.getStation().getId(), userId, report.getFuelType(), report.getStatus(),
        report.getPriceKz(), report.getQueueMinutes(), report.getNote(), report.getSource(), report.getCreatedAt());
  }
}
