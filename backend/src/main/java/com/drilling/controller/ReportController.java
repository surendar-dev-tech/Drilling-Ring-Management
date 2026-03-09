package com.drilling.controller;

import com.drilling.dto.DashboardChartDto;
import com.drilling.dto.DailyReportDto;
import com.drilling.dto.MonthlyReportDto;
import com.drilling.dto.RigPerformanceReportDto;
import com.drilling.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/daily")
    public ResponseEntity<DailyReportDto> getDailyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(reportService.getDailyReport(date));
    }

    @GetMapping("/monthly")
    public ResponseEntity<MonthlyReportDto> getMonthlyReport(
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(reportService.getMonthlyReport(year, month));
    }

    @GetMapping("/rig/{rigId}")
    public ResponseEntity<RigPerformanceReportDto> getRigReport(
            @PathVariable Long rigId,
            @RequestParam(defaultValue = "30") int limit) {
        return ResponseEntity.ok(reportService.getRigReport(rigId, limit));
    }

    @GetMapping("/dashboard-chart")
    public ResponseEntity<DashboardChartDto> getDashboardChart(
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(reportService.getDashboardChartData(days));
    }
}
