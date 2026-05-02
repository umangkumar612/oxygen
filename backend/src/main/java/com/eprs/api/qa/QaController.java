package com.eprs.api.qa;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/qa")
public class QaController {
    private final QaService service;

    public QaController(QaService service) {
        this.service = service;
    }

    @GetMapping
    public List<QaReview> list() {
        return service.list();
    }

    @PostMapping
    public QaReview create(@Valid @RequestBody QaReview payload) {
        return service.create(payload);
    }

    @PutMapping("/{id}")
    public QaReview update(@PathVariable String id, @Valid @RequestBody QaReview payload) {
        return service.update(id, payload);
    }
}
