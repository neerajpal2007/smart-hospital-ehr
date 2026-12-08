package com.hospital.quality.repository;

import com.hospital.quality.entity.DuplicatePatientReview;
import com.hospital.quality.enums.DuplicateReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DuplicatePatientReviewRepository
    extends JpaRepository<DuplicatePatientReview, UUID> {

    Optional<DuplicatePatientReview> findByPatientA_IdAndPatientB_Id(
        UUID patientAId, UUID patientBId
    );

    List<DuplicatePatientReview> findAllByStatusOrderByLastDetectedAtDesc(
        DuplicateReviewStatus status
    );

    List<DuplicatePatientReview> findAllByOrderByLastDetectedAtDesc();

    long countByStatus(DuplicateReviewStatus status);
}
