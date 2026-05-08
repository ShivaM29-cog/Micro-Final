package com.cognizant.reportingservice.controller;

import com.cognizant.reportingservice.dto.DashboardSummary;
import com.cognizant.reportingservice.dto.ReportRequest;
import com.cognizant.reportingservice.dto.ReportResponse;
import com.cognizant.reportingservice.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /** Live aggregated dashboard summary */
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardSummary> getDashboardSummary() {
        log.info("GET /api/reports/dashboard");
        return ResponseEntity.ok(reportService.getDashboardSummary());
    }

    /** Generate and persist a report snapshot */
    @PostMapping
    public ResponseEntity<ReportResponse> generateReport(
            @Valid @RequestBody ReportRequest request,
            @RequestParam Integer userId) {
        log.info("POST /api/reports userId={}", userId);
        return new ResponseEntity<>(reportService.generateReport(request, userId), HttpStatus.CREATED);
    }

    /** List all saved reports */
    @GetMapping
    public ResponseEntity<List<ReportResponse>> getAllReports() {
        log.info("GET /api/reports");
        return ResponseEntity.ok(reportService.getAllReports());
    }

    /** Get a single report by ID */
    @GetMapping("/{id}")
    public ResponseEntity<ReportResponse> getReportById(@PathVariable Integer id) {
        log.info("GET /api/reports/{}", id);
        return ResponseEntity.ok(reportService.getReportById(id));
    }

    /** Delete a report */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Integer id) {
        log.info("DELETE /api/reports/{}", id);
        reportService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }
}
