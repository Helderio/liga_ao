package com.helderio.ligaao.report;

import com.helderio.ligaao.report.ReportDtos.ReportDto;
import com.helderio.ligaao.report.ReportDtos.SubmitOfficialReportRequest;
import com.helderio.ligaao.report.ReportDtos.SubmitReportRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
  private final ReportService reportService;

  public ReportController(ReportService reportService) {
    this.reportService = reportService;
  }

  @PostMapping
  ReportDto submit(@Valid @RequestBody SubmitReportRequest request) {
    return reportService.submit(request);
  }

  @PostMapping("/official")
  ReportDto submitOfficial(@Valid @RequestBody SubmitOfficialReportRequest request) {
    return reportService.submitOfficial(request);
  }
}
