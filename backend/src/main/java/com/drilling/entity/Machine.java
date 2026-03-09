package com.drilling.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "machines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "machine_name", nullable = false)
    private String machineName;

    /** RPM multiplier for diesel_used = running_hours × rpm */
    @Column(name = "rpm")
    private Double rpm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rig_id", nullable = false)
    private Rig rig;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
