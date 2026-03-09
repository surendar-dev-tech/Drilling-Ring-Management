package com.drilling.dto;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineDto {

    private Long id;
    private String machineName;
    private Long rigId;
    /** Rig number for display (e.g. in list/view). */
    private String rigNumber;
    private Double rpm;
    private Instant createdAt;
}
