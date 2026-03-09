package com.drilling.controller;

import com.drilling.dto.RigDto;
import com.drilling.service.RigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("rigs")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class RigController {

    private final RigService rigService;

    @PostMapping
    public ResponseEntity<RigDto> create(@Valid @RequestBody RigDto dto) {
        RigDto created = rigService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<RigDto>> getAll() {
        return ResponseEntity.ok(rigService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RigDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(rigService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RigDto> update(@PathVariable Long id, @Valid @RequestBody RigDto dto) {
        return ResponseEntity.ok(rigService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        rigService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
