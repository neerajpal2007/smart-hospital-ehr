package com.hospital.quality.service;

import com.hospital.clinical.diagnosis.repository.DiagnosisRepository;
import com.hospital.clinical.observation.repository.ObservationRepository;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.quality.entity.DataQualityReport;
import com.hospital.quality.repository.DataQualityIssueRepository;
import com.hospital.quality.repository.DataQualityReportRepository;
import com.hospital.quality.repository.QualityRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataQualityServiceTest {
    @Mock PatientRepository patientRepository;
    @Mock DiagnosisRepository diagnosisRepository;
    @Mock ObservationRepository observationRepository;
    @Mock DataQualityReportRepository reportRepository;
    @Mock DataQualityIssueRepository issueRepository;
    @Mock QualityRuleRepository qualityRuleRepository;
    @Mock DuplicatePatientReviewService duplicatePatientReviewService;
    @InjectMocks DataQualityService service;

    @Test
    void emptyDatasetProducesPerfectBaselineAndZeroIssues() {
        when(patientRepository.findAll()).thenReturn(List.of());
        when(diagnosisRepository.findAll()).thenReturn(List.of());
        when(observationRepository.findAll()).thenReturn(List.of());
        when(qualityRuleRepository.findAllByEnabledTrueOrderByRuleCodeAsc()).thenReturn(List.of());
        when(reportRepository.save(any(DataQualityReport.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.runAssessment();

        assertEquals(0, response.issuesFound());
        assertEquals(0, response.qualityScore().compareTo(new BigDecimal("100.00")));
        ArgumentCaptor<DataQualityReport> report = ArgumentCaptor.forClass(DataQualityReport.class);
        verify(reportRepository).save(report.capture());
        assertEquals(0, report.getValue().getPatientsAssessed());
        verify(issueRepository).saveAll(List.of());
    }
}
