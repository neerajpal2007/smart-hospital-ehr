package com.hospital.ml.repository;

import com.hospital.ml.entity.ReadmissionPrediction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReadmissionPredictionRepository
        extends JpaRepository<ReadmissionPrediction, UUID> {

    List<ReadmissionPrediction> findAllByPatient_IdOrderByCreatedAtDesc(UUID patientId);
}
