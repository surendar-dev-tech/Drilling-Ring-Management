package com.drilling.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "diesel_calculations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DieselCalculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "daily_entry_id", nullable = false, unique = true)
    private DailyEntry dailyEntry;

    @Column(name = "consumed_hsd")
    private Double consumedHsd;

    @Column(name = "balance_hsd")
    private Double balanceHsd;

    @Column(name = "um_hsd")
    private Double umHsd;
}
