package com.hospital.quality.controller;

import com.hospital.quality.dto.*;
import com.hospital.quality.service.DataQualityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/data-quality")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DataQualityController {
    private final DataQualityService service;

    @PostMapping("/assessments")
    @ResponseStatus(HttpStatus.CREATED)
    public DataQualityReportResponse runAssessment() {
        return service.runAssessment();
    }

    @GetMapping("/reports")
    public Page<DataQualityReportResponse> getReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return service.getReports(page, size);
    }

    @GetMapping("/reports/{reportId}/issues")
    public List<DataQualityIssueResponse> getIssues(@PathVariable UUID reportId) {
        return service.getIssues(reportId);
    }
}
