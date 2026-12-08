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
    private final QualityRuleRepository qualityRuleRepository;
    private final DuplicatePatientReviewService duplicatePatientReviewService;

    @Transactional
    public DataQualityReportResponse runAssessment() {
        List<Patient> patients = patientRepository.findAll();
        List<Diagnosis> diagnoses = diagnosisRepository.findAll();
        List<Observation> observations = observationRepository.findAll();

        Map<String, QualityRule> activeRules = new HashMap<>();
        for (QualityRule rule : qualityRuleRepository.findAllByEnabledTrueOrderByRuleCodeAsc()) {
            activeRules.put(rule.getRuleCode(), rule);
        }

        List<PendingIssue> pending = new ArrayList<>();
        long[] counters = new long[] {0, 0}; // checks, passed checks

        for (Patient patient : patients) {
            evaluatePatient(patient, activeRules, pending, counters);
        }
        for (Diagnosis diagnosis : diagnoses) {
            evaluateDiagnosis(diagnosis, activeRules, pending, counters);
        }
        for (Observation observation : observations) {
            evaluateObservation(observation, activeRules, pending, counters);
        }

        QualityRule duplicateRule = activeRules.get("POTENTIAL_DUPLICATE_PATIENT");
        if (duplicateRule != null) {
            detectPotentialDuplicatePatients(patients, duplicateRule, pending);
        }

        BigDecimal score = counters[0] == 0
            ? new BigDecimal("100.00")
            : BigDecimal.valueOf(counters[1])
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(counters[0]), 2, RoundingMode.HALF_UP);

        DataQualityReport report = reportRepository.save(new DataQualityReport(
            patients.size(),
            diagnoses.size(),
            observations.size(),
            pending.size(),
            score
        ));

        List<DataQualityIssue> issues = pending.stream()
            .map(issue -> new DataQualityIssue(
                report,
                issue.resourceType(),
                issue.resourceId().toString(),
                issue.ruleCode(),
                issue.severity(),
                issue.description()
            ))
            .toList();

        issueRepository.saveAll(issues);
        return toResponse(report);
    }

    private void evaluatePatient(
        Patient patient,
        Map<String, QualityRule> rules,
        List<PendingIssue> issues,
        long[] counters
    ) {
        QualityRule rule = rules.get("PATIENT_DOB_MISSING");
        if (rule != null) {
            recordCheck(patient.getDateOfBirth() != null, patient.getId(), "PATIENT",
                rule, "Patient date of birth is missing.", issues, counters);
        }

        rule = rules.get("PATIENT_GENDER_MISSING");
        if (rule != null) {
            recordCheck(patient.getGender() != null, patient.getId(), "PATIENT",
                rule, "Patient gender is not recorded.", issues, counters);
        }

        rule = rules.get("PATIENT_PHONE_MISSING");
        if (rule != null) {
            recordCheck(patient.getPhone() != null && !patient.getPhone().isBlank(),
                patient.getId(), "PATIENT", rule,
                "Patient contact phone is missing.", issues, counters);
        }
    }

    private void evaluateDiagnosis(
        Diagnosis diagnosis,
        Map<String, QualityRule> rules,
        List<PendingIssue> issues,
        long[] counters
    ) {
        QualityRule rule = rules.get("DIAGNOSIS_CODE_MISSING");
        if (rule != null) {
            recordCheck(diagnosis.getCode() != null && !diagnosis.getCode().isBlank(),
                diagnosis.getId(), "DIAGNOSIS", rule,
                "Diagnosis code is missing.", issues, counters);
        }

        rule = rules.get("DIAGNOSIS_DISPLAY_MISSING");
        if (rule != null) {
            recordCheck(diagnosis.getDisplayName() != null && !diagnosis.getDisplayName().isBlank(),
                diagnosis.getId(), "DIAGNOSIS", rule,
                "Diagnosis display name is missing.", issues, counters);
        }
    }

    private void evaluateObservation(
        Observation observation,
        Map<String, QualityRule> rules,
        List<PendingIssue> issues,
        long[] counters
    ) {
        QualityRule rule = rules.get("OBSERVATION_UNIT_MISSING");
        if (rule != null) {
            recordCheck(observation.getUnit() != null && !observation.getUnit().isBlank(),
                observation.getId(), "OBSERVATION", rule,
                "Observation unit is missing.", issues, counters);
        }

        rule = rules.get("OBSERVATION_TIME_MISSING");
        if (rule != null) {
            recordCheck(observation.getMeasuredAt() != null, observation.getId(),
                "OBSERVATION", rule,
                "Observation measurement timestamp is missing.", issues, counters);
        }

        rule = rules.get("OBSERVATION_NON_POSITIVE");
        if (rule != null) {
            recordCheck(observation.getValue() != null && observation.getValue().signum() > 0,
                observation.getId(), "OBSERVATION", rule,
                "Observation value is zero, negative or missing; verify the recorded value and measurement type.",
                issues, counters);
        }
    }

    private void recordCheck(
        boolean passed,
        UUID resourceId,
        String resourceType,
        QualityRule rule,
        String description,
        List<PendingIssue> issues,
        long[] counters
    ) {
        counters[0]++;
        if (passed) {
            counters[1]++;
        } else {
            issues.add(new PendingIssue(
                resourceType,
                resourceId,
                rule.getRuleCode(),
                rule.getSeverity().name(),
                description
            ));
        }
    }

    private void detectPotentialDuplicatePatients(
        List<Patient> patients,
        QualityRule rule,
        List<PendingIssue> issues
    ) {
        Map<String, Patient> seen = new HashMap<>();
        for (Patient patient : patients) {
            if (patient.getDateOfBirth() == null
                || patient.getFirstName() == null
                || patient.getLastName() == null) {
                continue;
            }

            String key = (
                patient.getFirstName().trim() + "|"
                + patient.getLastName().trim() + "|"
                + patient.getDateOfBirth()
            ).toLowerCase(Locale.ROOT);

            Patient previous = seen.putIfAbsent(key, patient);
            if (previous != null) {
                duplicatePatientReviewService.recordCandidate(previous, patient);
                issues.add(new PendingIssue(
                    "PATIENT",
                    patient.getId(),
                    rule.getRuleCode(),
                    rule.getSeverity().name(),
                    "Patient demographics match another record; review the duplicate-patient workflow before taking action."
                ));
            }
        }
    }

    @Transactional(readOnly = true)
    public Page<DataQualityReportResponse> getReports(int page, int size) {
        validatePage(page, size);
        return reportRepository.findAll(PageRequest.of(
            page, size, Sort.by(Sort.Direction.DESC, "assessedAt")
        )).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<DataQualityIssueResponse> getIssues(UUID reportId) {
        if (!reportRepository.existsById(reportId)) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.NOT_FOUND,
                "Quality report not found"
            );
        }

        return issueRepository.findAllByReport_IdOrderByDetectedAtDesc(reportId)
            .stream()
            .map(issue -> new DataQualityIssueResponse(
                issue.getId(),
                issue.getResourceType(),
                issue.getResourceId(),
                issue.getRuleCode(),
                issue.getSeverity(),
                issue.getDescription(),
                issue.getDetectedAt()
            ))
            .toList();
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "page must be >= 0 and size must be between 1 and 100"
            );
        }
    }

    private DataQualityReportResponse toResponse(DataQualityReport report) {
        return new DataQualityReportResponse(
            report.getId(),
            report.getAssessedAt(),
            report.getPatientsAssessed(),
            report.getDiagnosesAssessed(),
            report.getObservationsAssessed(),
            report.getIssuesFound(),
            report.getQualityScore()
        );
    }

    private record PendingIssue(
        String resourceType,
        UUID resourceId,
        String ruleCode,
        String severity,
        String description
    ) {
    }
}
