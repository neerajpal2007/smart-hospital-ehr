package com.hospital.ml.service;

import com.hospital.ml.client.MlPredictionClient;
import com.hospital.ml.dto.MlPredictionRequest;
import com.hospital.ml.dto.ReadmissionPredictionResponse;
import com.hospital.ml.dto.ReadmissionPredictionRecordResponse;
import com.hospital.ml.entity.ReadmissionPrediction;
import com.hospital.ml.repository.ReadmissionPredictionRepository;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.user.entity.User;
import com.hospital.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class MlPredictionService {

    private final MlPredictionClient mlPredictionClient;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final ReadmissionPredictionRepository predictionRepository;

    public MlPredictionService(
            MlPredictionClient mlPredictionClient,
            PatientRepository patientRepository,
            UserRepository userRepository,
            ReadmissionPredictionRepository predictionRepository) {
        this.mlPredictionClient = mlPredictionClient;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.predictionRepository = predictionRepository;
    }

    public ReadmissionPredictionResponse predict(MlPredictionRequest request) {
        try {
            return mlPredictionClient.predict(request);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "The ML prediction service is currently unavailable",
                    exception);
        }
    }

    @Transactional
    public ReadmissionPredictionRecordResponse predictForPatient(
            UUID patientId,
            MlPredictionRequest request,
            String username) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient not found"));

        User requestingUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user was not found"));

        ReadmissionPredictionResponse result = predict(request);

        ReadmissionPrediction record = new ReadmissionPrediction();
        record.setPatient(patient);
        record.setCreatedBy(requestingUser);
        record.setPrediction(result.prediction());
        record.setPredictionLabel(result.predictionLabel());
        record.setReadmissionProbability(result.readmissionProbability());
        record.setReadmissionProbabilityPercent(result.readmissionProbabilityPercent());
        record.setThreshold(result.threshold());
        record.setModel(result.model());
        record.setDisclaimer(result.disclaimer());

        return toRecordResponse(predictionRepository.save(record));
    }

    @Transactional(readOnly = true)
    public List<ReadmissionPredictionRecordResponse> getPatientHistory(UUID patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }

        return predictionRepository.findAllByPatient_IdOrderByCreatedAtDesc(patientId)
                .stream()
                .map(this::toRecordResponse)
                .toList();
    }

    private ReadmissionPredictionRecordResponse toRecordResponse(ReadmissionPrediction record) {
        return new ReadmissionPredictionRecordResponse(
                record.getId(),
                record.getPatient().getId(),
                record.getPrediction(),
                record.getPredictionLabel(),
                record.getReadmissionProbability(),
                record.getReadmissionProbabilityPercent(),
                record.getThreshold(),
                record.getModel(),
                record.getDisclaimer(),
                record.getCreatedAt());
    }
}
