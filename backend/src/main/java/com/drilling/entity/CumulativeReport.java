package com.drilling.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "cumulative_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CumulativeReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rig_id", nullable = false)
    private Rig rig;

    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    @Column(name = "previous_um_meter")
    private Double previousUmMeter;

    @Column(name = "today_meter")
    private Double todayMeter;

    @Column(name = "um_meter")
    private Double umMeter;

    @Column(name = "previous_ob_meter")
    private Double previousObMeter;

    @Column(name = "today_ob")
    private Double todayOb;

    @Column(name = "ob_meter")
    private Double obMeter;

    @Column(name = "previous_coal_meter")
    private Double previousCoalMeter;

    @Column(name = "today_coal")
    private Double todayCoal;

    @Column(name = "coal_meter")
    private Double coalMeter;

    @Column(name = "previous_cum_hsd")
    private Double previousCumHsd;

    @Column(name = "today_hsd")
    private Double todayHsd;

    @Column(name = "cum_hsd")
    private Double cumHsd;
}
