package com.hospital.quality.controller;

import com.hospital.quality.dto.DataQualityAlertResponse;
import com.hospital.quality.service.DataQualityAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/data-quality/alerts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DataQualityAlertController {

    private final DataQualityAlertService service;

    @GetMapping
    public List<DataQualityAlertResponse> getAlerts(
        @RequestParam(defaultValue = "false") boolean openOnly
    ) {
        return service.getAlerts(openOnly);
    }

    @PatchMapping("/{id}/acknowledge")
    public DataQualityAlertResponse acknowledge(
        @PathVariable UUID id,
        Authentication authentication
    ) {
        return service.acknowledge(id, authentication.getName());
    }
}
