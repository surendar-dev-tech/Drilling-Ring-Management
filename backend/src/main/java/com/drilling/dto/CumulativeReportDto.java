package com.drilling.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CumulativeReportDto {

    private Long id;
    private Long rigId;
    private LocalDate reportDate;

    private Double previousUmMeter;
    private Double todayMeter;
    private Double umMeter;

    private Double previousObMeter;
    private Double todayOb;
    private Double obMeter;

    private Double previousCoalMeter;
    private Double todayCoal;
    private Double coalMeter;

    private Double previousCumHsd;
    private Double todayHsd;
    private Double cumHsd;
}
