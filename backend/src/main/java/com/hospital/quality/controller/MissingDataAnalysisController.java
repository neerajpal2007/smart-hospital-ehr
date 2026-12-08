package com.hospital.quality.controller;

import com.hospital.quality.dto.MissingDataAnalysisResponse;
import com.hospital.quality.service.MissingDataAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/data-quality/missing-data")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class MissingDataAnalysisController {

    private final MissingDataAnalysisService service;

    @GetMapping
    public MissingDataAnalysisResponse analyze() {
        return service.analyze();
    }
}
