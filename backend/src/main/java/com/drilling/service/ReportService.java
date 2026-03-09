package com.drilling.service;

import com.drilling.dto.*;
import com.drilling.repository.DailyEntryRepository;
import com.drilling.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final DailyEntryService dailyEntryService;
    private final RigService rigService;
    private final DailyEntryRepository dailyEntryRepository;

    private Long currentCompanyId() {
        Long id = SecurityUtils.getCurrentCompanyId();
        if (id == null) throw new RuntimeException("Not authenticated");
        return id;
    }

    @Transactional(readOnly = true)
    public DailyReportDto getDailyReport(LocalDate date) {
        List<DailyEntryResponseDto> entries = dailyEntryService.getDailyEntries(date);
        DashboardSummaryDto summary = computeDailySummary(entries);
        return DailyReportDto.builder()
                .date(date)
                .entries(entries)
                .summary(summary)
                .build();
    }

    @Transactional(readOnly = true)
    public MonthlyReportDto getMonthlyReport(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<DailyEntryResponseDto> entries = dailyEntryRepository.findByRig_Company_IdAndDateBetweenOrderByDateDesc(currentCompanyId(), start, end).stream()
                .map(e -> dailyEntryService.getById(e.getId()))
                .toList();
        double totalMeters = entries.stream()
                .mapToDouble(e -> e.getTotalMeter() != null ? e.getTotalMeter() : 0)
                .sum();
        double totalDiesel = entries.stream()
                .mapToDouble(e -> e.getDieselCalculation() != null && e.getDieselCalculation().getConsumedHsd() != null
                        ? e.getDieselCalculation().getConsumedHsd() : 0)
                .sum();
        int totalHoles = entries.stream()
                .mapToInt(e -> e.getTotalHoles() != null ? e.getTotalHoles() : 0)
                .sum();
        return MonthlyReportDto.builder()
                .month(ym)
                .entries(entries)
                .totalMeters(totalMeters)
                .totalDieselConsumed(totalDiesel)
                .totalHoles(totalHoles)
                .build();
    }

    @Transactional(readOnly = true)
    public RigPerformanceReportDto getRigReport(Long rigId, int entriesLimit) {
        RigDto rig = rigService.findById(rigId);
        List<DailyEntryResponseDto> recentEntries = dailyEntryService.getEntriesByRig(rigId, entriesLimit);
        DashboardSummaryDto summary = computeSummaryFromEntries(recentEntries);
        return RigPerformanceReportDto.builder()
                .rig(rig)
                .recentEntries(recentEntries)
                .summary(summary)
                .build();
    }

    private DashboardSummaryDto computeDailySummary(List<DailyEntryResponseDto> entries) {
        return computeSummaryFromEntries(entries);
    }

    private DashboardSummaryDto computeSummaryFromEntries(List<DailyEntryResponseDto> entries) {
        double totalMeter = entries.stream()
                .mapToDouble(e -> e.getTotalMeter() != null ? e.getTotalMeter() : 0)
                .sum();
        double totalDiesel = entries.stream()
                .mapToDouble(e -> e.getDieselCalculation() != null && e.getDieselCalculation().getConsumedHsd() != null
                        ? e.getDieselCalculation().getConsumedHsd() : 0)
                .sum();
        int totalHoles = entries.stream()
                .mapToInt(e -> e.getTotalHoles() != null ? e.getTotalHoles() : 0)
                .sum();
        double remainingDiesel = entries.stream()
                .mapToDouble(e -> e.getDieselCalculation() != null && e.getDieselCalculation().getBalanceHsd() != null
                        ? e.getDieselCalculation().getBalanceHsd() : 0)
                .sum();
        return DashboardSummaryDto.builder()
                .totalMeterToday(totalMeter)
                .totalDieselConsumed(totalDiesel)
                .totalHolesDrilled(totalHoles)
                .remainingDiesel(remainingDiesel)
                .build();
    }
}
