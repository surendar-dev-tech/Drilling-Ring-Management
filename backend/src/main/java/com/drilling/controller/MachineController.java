package com.drilling.controller;

import com.drilling.dto.MachineDto;
import com.drilling.service.MachineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("machines")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class MachineController {

    private final MachineService machineService;

    @PostMapping
    public ResponseEntity<MachineDto> create(@Valid @RequestBody MachineDto dto) {
        MachineDto created = machineService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<MachineDto>> getAll() {
        return ResponseEntity.ok(machineService.findAll());
    }

    @GetMapping("/rig/{rigId}")
    public ResponseEntity<List<MachineDto>> getByRigId(@PathVariable Long rigId) {
        return ResponseEntity.ok(machineService.findByRigId(rigId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MachineDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(machineService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MachineDto> update(@PathVariable Long id, @Valid @RequestBody MachineDto dto) {
        return ResponseEntity.ok(machineService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        machineService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
