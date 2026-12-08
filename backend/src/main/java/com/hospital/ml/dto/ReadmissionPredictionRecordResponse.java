package com.hospital.ml.dto;

import java.time.Instant;
import java.util.UUID;

public record ReadmissionPredictionRecordResponse(
        UUID id,
        UUID patientId,
        Integer prediction,
        String predictionLabel,
        Double readmissionProbability,
        Double readmissionProbabilityPercent,
        Double threshold,
        String model,
        String disclaimer,
        Instant createdAt) {
}
