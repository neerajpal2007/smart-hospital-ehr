package com.hospital.quality.controller;

import com.hospital.quality.dto.DataQualityDashboardResponse;
import com.hospital.quality.service.DataQualityDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/data-quality/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DataQualityDashboardController {

    private final DataQualityDashboardService service;

    @GetMapping
    public DataQualityDashboardResponse getDashboard() {
        return service.getDashboard();
    }
}
