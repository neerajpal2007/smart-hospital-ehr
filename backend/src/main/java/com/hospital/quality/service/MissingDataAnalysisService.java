package com.hospital.quality.service;

import com.hospital.clinical.diagnosis.entity.Diagnosis;
import com.hospital.clinical.diagnosis.repository.DiagnosisRepository;
import com.hospital.clinical.observation.entity.Observation;
import com.hospital.clinical.observation.repository.ObservationRepository;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.quality.dto.MissingDataAnalysisResponse;
import com.hospital.quality.dto.MissingDataFieldStatistic;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MissingDataAnalysisService {

    private final PatientRepository patientRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final ObservationRepository observationRepository;

    @Transactional(readOnly = true)
    public MissingDataAnalysisResponse analyze() {
        List<Patient> patients = patientRepository.findAll();
        List<Diagnosis> diagnoses = diagnosisRepository.findAll();
        List<Observation> observations = observationRepository.findAll();

        List<MissingDataFieldStatistic> fields = new ArrayList<>();
        long missingValues = 0L;

        missingValues += add(fields, "PATIENT", "dateOfBirth", patients.size(),
            patients.stream().filter(p -> p.getDateOfBirth() == null).count());
        missingValues += add(fields, "PATIENT", "gender", patients.size(),
            patients.stream().filter(p -> p.getGender() == null).count());
        missingValues += add(fields, "PATIENT", "phone", patients.size(),
            patients.stream().filter(p -> isBlank(p.getPhone())).count());
        missingValues += add(fields, "PATIENT", "address", patients.size(),
            patients.stream().filter(p -> isBlank(p.getAddress())).count());
        missingValues += add(fields, "DIAGNOSIS", "codeSystem", diagnoses.size(),
            diagnoses.stream().filter(d -> isBlank(d.getCodeSystem())).count());
        missingValues += add(fields, "DIAGNOSIS", "code", diagnoses.size(),
            diagnoses.stream().filter(d -> isBlank(d.getCode())).count());
        missingValues += add(fields, "DIAGNOSIS", "displayName", diagnoses.size(),
            diagnoses.stream().filter(d -> isBlank(d.getDisplayName())).count());
        missingValues += add(fields, "OBSERVATION", "value", observations.size(),
            observations.stream().filter(o -> o.getValue() == null).count());
        missingValues += add(fields, "OBSERVATION", "unit", observations.size(),
            observations.stream().filter(o -> isBlank(o.getUnit())).count());
        missingValues += add(fields, "OBSERVATION", "measuredAt", observations.size(),
            observations.stream().filter(o -> o.getMeasuredAt() == null).count());

        long totalRecords = (long) patients.size() + diagnoses.size() + observations.size();

        return new MissingDataAnalysisResponse(
            Instant.now(),
            totalRecords,
            missingValues,
            List.copyOf(fields),
            "These are descriptive missing-value statistics only. They do not establish whether data are MCAR, MAR or MNAR. Investigating those mechanisms requires analysis of missingness patterns, observed covariates, collection workflows and, where appropriate, statistical tests or sensitivity analysis."
        );
    }

    private long add(
        List<MissingDataFieldStatistic> fields,
        String resourceType,
        String fieldName,
        long total,
        long missing
    ) {
        BigDecimal percentage = total == 0
            ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.valueOf(missing)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        fields.add(new MissingDataFieldStatistic(
            resourceType, fieldName, total, missing, percentage
        ));
        return missing;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
