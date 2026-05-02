package com.eprs.api.forms;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/forms")
public class FormController {
    private final FormService service;

    public FormController(FormService service) {
        this.service = service;
    }

    @GetMapping
    public List<FormDefinition> listDefinitions() {
        return service.listDefinitions();
    }

    @PostMapping
    public FormDefinition createDefinition(@Valid @RequestBody FormDefinition payload) {
        return service.createDefinition(payload);
    }

    @PutMapping("/{id}")
    public FormDefinition updateDefinition(@PathVariable String id, @Valid @RequestBody FormDefinition payload) {
        return service.updateDefinition(id, payload);
    }

    @GetMapping("/submissions")
    public List<FormSubmission> listSubmissions() {
        return service.listSubmissions();
    }

    @PostMapping("/{id}/submissions")
    public FormSubmission createSubmission(@PathVariable String id, @RequestBody Map<String, Object> payload) {
        return service.createSubmission(id, payload);
    }
}
