package com.drilling.service;

import com.drilling.dto.MachineDto;
import com.drilling.entity.Machine;
import com.drilling.entity.Rig;
import com.drilling.repository.MachineRepository;
import com.drilling.repository.RigRepository;
import com.drilling.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MachineService {

    private final MachineRepository machineRepository;
    private final RigRepository rigRepository;

    private Long currentCompanyId() {
        Long id = SecurityUtils.getCurrentCompanyId();
        if (id == null) throw new RuntimeException("Not authenticated");
        return id;
    }

    @Transactional(readOnly = true)
    public List<MachineDto> findAll() {
        return machineRepository.findByRig_Company_Id(currentCompanyId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MachineDto> findByRigId(Long rigId) {
        Rig rig = rigRepository.findByIdAndCompanyId(rigId, currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Rig not found with id: " + rigId));
        return machineRepository.findByRigId(rig.getId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MachineDto findById(Long id) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Machine not found with id: " + id));
        if (!machine.getRig().getCompany().getId().equals(currentCompanyId())) {
            throw new RuntimeException("Machine not found with id: " + id);
        }
        return toDto(machine);
    }

    @Transactional
    public MachineDto create(MachineDto dto) {
        Rig rig = rigRepository.findByIdAndCompanyId(dto.getRigId(), currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Rig not found with id: " + dto.getRigId()));
        Machine machine = Machine.builder()
                .machineName(dto.getMachineName())
                .rpm(dto.getRpm())
                .rig(rig)
                .build();
        machine = machineRepository.save(machine);
        return toDto(machine);
    }

    @Transactional
    public MachineDto update(Long id, MachineDto dto) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Machine not found with id: " + id));
        if (!machine.getRig().getCompany().getId().equals(currentCompanyId())) {
            throw new RuntimeException("Machine not found with id: " + id);
        }
        Rig rig = rigRepository.findByIdAndCompanyId(dto.getRigId(), currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Rig not found with id: " + dto.getRigId()));
        machine.setMachineName(dto.getMachineName());
        machine.setRig(rig);
        machine.setRpm(dto.getRpm());
        machine = machineRepository.save(machine);
        return toDto(machine);
    }

    @Transactional
    public void delete(Long id) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Machine not found with id: " + id));
        if (!machine.getRig().getCompany().getId().equals(currentCompanyId())) {
            throw new RuntimeException("Machine not found with id: " + id);
        }
        machineRepository.delete(machine);
    }

    private MachineDto toDto(Machine machine) {
        return MachineDto.builder()
                .id(machine.getId())
                .machineName(machine.getMachineName())
                .rigId(machine.getRig().getId())
                .rigNumber(machine.getRig() != null ? machine.getRig().getRigNumber() : null)
                .rpm(machine.getRpm())
                .createdAt(machine.getCreatedAt())
                .build();
    }
}
