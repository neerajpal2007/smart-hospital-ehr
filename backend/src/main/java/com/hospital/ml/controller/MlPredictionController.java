package com.hospital.ml.controller;

import com.hospital.ml.dto.MlPredictionRequest;
import com.hospital.ml.dto.ReadmissionPredictionRecordResponse;
import com.hospital.ml.dto.ReadmissionPredictionResponse;
import com.hospital.ml.service.MlPredictionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ml/readmission")
public class MlPredictionController {

    private final MlPredictionService mlPredictionService;

    public MlPredictionController(MlPredictionService mlPredictionService) {
        this.mlPredictionService = mlPredictionService;
    }

    /**
     * Unlinked research endpoint retained for model connectivity checks.
     * Use the patient-scoped endpoint for predictions that belong in the EHR.
     */
    @PostMapping("/predict")
    public ResponseEntity<ReadmissionPredictionResponse> predict(
            @Valid @RequestBody MlPredictionRequest request) {
        return ResponseEntity.ok(mlPredictionService.predict(request));
    }

    @PostMapping("/patients/{patientId}/predict")
    public ResponseEntity<ReadmissionPredictionRecordResponse> predictForPatient(
            @PathVariable UUID patientId,
            @Valid @RequestBody MlPredictionRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(mlPredictionService.predictForPatient(
                patientId, request, authentication.getName()));
    }

    @GetMapping("/patients/{patientId}/history")
    public ResponseEntity<List<ReadmissionPredictionRecordResponse>> getPatientHistory(
            @PathVariable UUID patientId) {
        return ResponseEntity.ok(mlPredictionService.getPatientHistory(patientId));
    }
}
