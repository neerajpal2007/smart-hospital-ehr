package com.hospital.quality.service;

import com.hospital.clinical.diagnosis.entity.Diagnosis;
import com.hospital.clinical.diagnosis.repository.DiagnosisRepository;
import com.hospital.clinical.observation.entity.Observation;
import com.hospital.clinical.observation.repository.ObservationRepository;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.quality.dto.*;
import com.hospital.quality.entity.*;
import com.hospital.quality.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DataQualityService {
    private final PatientRepository patientRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final ObservationRepository observationRepository;
    private final DataQualityReportRepository reportRepository;
    private final DataQualityIssueRepository issueRepository;

    @Transactional
    public DataQualityReportResponse runAssessment() {
        List<Patient> patients = patientRepository.findAll();
        List<Diagnosis> diagnoses = diagnosisRepository.findAll();
        List<Observation> observations = observationRepository.findAll();
        List<PendingIssue> pending = new ArrayList<>();

        long checks = 0;
        long passed = 0;

        for (Patient p : patients) {
            checks += 3;
            if (p.getDateOfBirth() != null) passed++;
            else pending.add(new PendingIssue("PATIENT", p.getId(), "PATIENT_DOB_MISSING", "MEDIUM",
                "Patient date of birth is missing."));
            if (p.getGender() != null) passed++;
            else pending.add(new PendingIssue("PATIENT", p.getId(), "PATIENT_GENDER_MISSING", "LOW",
                "Patient gender is not recorded."));
            if (p.getPhone() != null && !p.getPhone().isBlank()) passed++;
            else pending.add(new PendingIssue("PATIENT", p.getId(), "PATIENT_PHONE_MISSING", "LOW",
                "Patient contact phone is missing."));
        }

        for (Diagnosis d : diagnoses) {
            checks += 2;
            if (d.getCode() != null && !d.getCode().isBlank()) passed++;
            else pending.add(new PendingIssue("DIAGNOSIS", d.getId(), "DIAGNOSIS_CODE_MISSING", "HIGH",
                "Diagnosis code is missing."));
            if (d.getDisplayName() != null && !d.getDisplayName().isBlank()) passed++;
            else pending.add(new PendingIssue("DIAGNOSIS", d.getId(), "DIAGNOSIS_DISPLAY_MISSING", "HIGH",
                "Diagnosis display name is missing."));
        }

        for (Observation o : observations) {
            checks += 3;
            if (o.getUnit() != null && !o.getUnit().isBlank()) passed++;
            else pending.add(new PendingIssue("OBSERVATION", o.getId(), "OBSERVATION_UNIT_MISSING", "MEDIUM",
                "Observation unit is missing."));
            if (o.getMeasuredAt() != null) passed++;
            else pending.add(new PendingIssue("OBSERVATION", o.getId(), "OBSERVATION_TIME_MISSING", "MEDIUM",
                "Observation measurement timestamp is missing."));
            if (o.getValue() != null && o.getValue().signum() > 0) passed++;
            else pending.add(new PendingIssue("OBSERVATION", o.getId(), "OBSERVATION_NON_POSITIVE", "HIGH",
                "Observation value is zero, negative or missing; verify the recorded value and measurement type."));
        }

        detectPotentialDuplicatePatients(patients, pending);

        BigDecimal score = checks == 0 ? new BigDecimal("100.00") :
            BigDecimal.valueOf(passed).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(checks), 2, RoundingMode.HALF_UP);

        DataQualityReport report = reportRepository.save(new DataQualityReport(
            patients.size(), diagnoses.size(), observations.size(), pending.size(), score));

        List<DataQualityIssue> issues = pending.stream()
            .map(i -> new DataQualityIssue(report, i.resourceType(), i.resourceId().toString(),
                i.ruleCode(), i.severity(), i.description()))
            .toList();
        issueRepository.saveAll(issues);
        return toResponse(report);
    }

    private void detectPotentialDuplicatePatients(List<Patient> patients, List<PendingIssue> issues) {
        Map<String, Patient> seen = new HashMap<>();
        for (Patient p : patients) {
            if (p.getDateOfBirth() == null || p.getFirstName() == null || p.getLastName() == null) continue;
            String key = (p.getFirstName().trim() + "|" + p.getLastName().trim() + "|" +
                p.getDateOfBirth()).toLowerCase(Locale.ROOT);
            Patient previous = seen.putIfAbsent(key, p);
            if (previous != null) {
                issues.add(new PendingIssue("PATIENT", p.getId(), "POTENTIAL_DUPLICATE_PATIENT", "MEDIUM",
                    "Patient demographics match another record; verify identity before merging."));
            }
        }
    }

    @Transactional(readOnly = true)
    public Page<DataQualityReportResponse> getReports(int page, int size) {
        validatePage(page, size);
        return reportRepository.findAll(PageRequest.of(page, size,
            Sort.by(Sort.Direction.DESC, "assessedAt"))).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<DataQualityIssueResponse> getIssues(UUID reportId) {
        if (!reportRepository.existsById(reportId)) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.NOT_FOUND, "Quality report not found");
        }
        return issueRepository.findAllByReport_IdOrderByDetectedAtDesc(reportId).stream()
            .map(i -> new DataQualityIssueResponse(i.getId(), i.getResourceType(), i.getResourceId(),
                i.getRuleCode(), i.getSeverity(), i.getDescription(), i.getDetectedAt()))
            .toList();
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");
        }
    }

    private DataQualityReportResponse toResponse(DataQualityReport r) {
        return new DataQualityReportResponse(r.getId(), r.getAssessedAt(),
            r.getPatientsAssessed(), r.getDiagnosesAssessed(), r.getObservationsAssessed(),
            r.getIssuesFound(), r.getQualityScore());
    }

    private record PendingIssue(String resourceType, UUID resourceId, String ruleCode,
                                String severity, String description) {}
}
