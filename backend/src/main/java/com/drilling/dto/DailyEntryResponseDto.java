package com.drilling.dto;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyEntryResponseDto {

    private Long id;
    private LocalDate date;
    private Long rigId;
    private String rigNumber;

    private Integer totalHoles;
    private Double totalMeter;
    private Double previousHsd;
    private Double newHsd;
    private Double availableHsd;
    private Double todayOb;
    private Double todayCoal;

    private Double previousUmMeter;
    private Double todayUmMeter;
    private Double previousObMeter;
    private Double previousCoalMeter;
    private Double umMeter;
    private Double obMeter;
    private Double coalMeter;
    private Double consumedHsd;
    private Double remainingHsd;
    /** UM HSD = previous_um_hsd + remaining_hsd (cumulative). */
    private Double umHsd;
    /** Previous day's um_hsd; used on edit form for live UM HSD preview. */
    private Double previousUmHsd;

    private DieselCalculationDto dieselCalculation;
    private List<MachineMeterEntryResponseDto> machineMeterEntries;

    private CumulativeReportDto cumulativeReport;

    private Instant createdAt;
}
