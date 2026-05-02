package com.eprs.api.patients;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientRecordController {
    private final PatientRecordService service;

    public PatientRecordController(PatientRecordService service) {
        this.service = service;
    }

    @GetMapping
    public List<PatientRecord> list() {
        return service.list();
    }

    @PostMapping
    public PatientRecord create(@Valid @RequestBody PatientRecord payload) {
        return service.create(payload);
    }

    @PutMapping("/{id}")
    public PatientRecord update(@PathVariable String id, @Valid @RequestBody PatientRecord payload) {
        return service.update(id, payload);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
