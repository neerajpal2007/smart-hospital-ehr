package com.hospital.quality.controller;

import com.hospital.quality.dto.DuplicatePatientReviewResponse;
import com.hospital.quality.dto.DuplicateReviewDecisionRequest;
import com.hospital.quality.enums.DuplicateReviewStatus;
import com.hospital.quality.service.DuplicatePatientReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/data-quality/duplicate-reviews")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DuplicatePatientReviewController {

    private final DuplicatePatientReviewService service;

    @GetMapping
    public List<DuplicatePatientReviewResponse> getReviews(
        @RequestParam(required = false) DuplicateReviewStatus status
    ) {
        return service.getReviews(status);
    }

    @PatchMapping("/{reviewId}/decision")
    @ResponseStatus(HttpStatus.OK)
    public DuplicatePatientReviewResponse decide(
        @PathVariable UUID reviewId,
        @Valid @RequestBody DuplicateReviewDecisionRequest request
    ) {
        return service.decide(reviewId, request);
    }
}
