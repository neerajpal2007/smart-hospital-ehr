package com.hospital.quality.service;

import com.hospital.patient.entity.Patient;
import com.hospital.quality.dto.DuplicatePatientReviewResponse;
import com.hospital.quality.dto.DuplicateReviewDecisionRequest;
import com.hospital.quality.entity.DuplicatePatientReview;
import com.hospital.quality.enums.DuplicateReviewStatus;
import com.hospital.quality.repository.DuplicatePatientReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DuplicatePatientReviewService {

    private final DuplicatePatientReviewRepository repository;

    @Transactional
    public void recordCandidate(Patient first, Patient second) {
        if (first.getId().equals(second.getId())) {
            return;
        }

        Patient patientA = first.getId().compareTo(second.getId()) < 0 ? first : second;
        Patient patientB = patientA == first ? second : first;

        DuplicatePatientReview review = repository
            .findByPatientA_IdAndPatientB_Id(patientA.getId(), patientB.getId())
            .orElse(null);

        if (review == null) {
            repository.save(new DuplicatePatientReview(patientA, patientB));
        } else if (review.getStatus() == DuplicateReviewStatus.OPEN) {
            review.markDetectedAgain();
        }
    }

    @Transactional(readOnly = true)
    public List<DuplicatePatientReviewResponse> getReviews(DuplicateReviewStatus status) {
        List<DuplicatePatientReview> reviews = status == null
            ? repository.findAllByOrderByLastDetectedAtDesc()
            : repository.findAllByStatusOrderByLastDetectedAtDesc(status);

        return reviews.stream().map(this::toResponse).toList();
    }

    @Transactional
    public DuplicatePatientReviewResponse decide(
        UUID reviewId,
        DuplicateReviewDecisionRequest request
    ) {
        DuplicatePatientReview review = repository.findById(reviewId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Duplicate patient review not found"
            ));

        String reviewer = SecurityContextHolder.getContext()
            .getAuthentication().getName();

        try {
            review.decide(request.status(), reviewer, request.decisionNote());
        } catch (IllegalArgumentException | IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }

        return toResponse(review);
    }

    private DuplicatePatientReviewResponse toResponse(DuplicatePatientReview review) {
        Patient a = review.getPatientA();
        Patient b = review.getPatientB();

        return new DuplicatePatientReviewResponse(
            review.getId(),
            a.getId(),
            a.getMedicalRecordNumber(),
            fullName(a),
            b.getId(),
            b.getMedicalRecordNumber(),
            fullName(b),
            review.getStatus(),
            review.getDetectionCount(),
            review.getFirstDetectedAt(),
            review.getLastDetectedAt(),
            review.getReviewedBy(),
            review.getReviewedAt(),
            review.getDecisionNote()
        );
    }

    private String fullName(Patient patient) {
        return (patient.getFirstName() + " " + patient.getLastName()).trim();
    }
}
