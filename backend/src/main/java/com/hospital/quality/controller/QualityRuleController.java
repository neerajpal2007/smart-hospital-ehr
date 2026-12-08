package com.hospital.quality.controller;

import com.hospital.quality.dto.QualityRuleRequest;
import com.hospital.quality.dto.QualityRuleResponse;
import com.hospital.quality.service.QualityRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/data-quality/rules")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class QualityRuleController {

    private final QualityRuleService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QualityRuleResponse create(
        @RequestParam String ruleCode,
        @Valid @RequestBody QualityRuleRequest request
    ) {
        return service.create(ruleCode, request);
    }

    @GetMapping
    public List<QualityRuleResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/enabled")
    public List<QualityRuleResponse> getEnabled() {
        return service.getEnabled();
    }

    @PutMapping("/{id}")
    public QualityRuleResponse update(
        @PathVariable UUID id,
        @Valid @RequestBody QualityRuleRequest request
    ) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeStatus(
        @PathVariable UUID id,
        @RequestParam boolean enabled
    ) {
        service.changeStatus(id, enabled);
    }
}
