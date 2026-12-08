package com.hospital.quality.service;

import com.hospital.quality.enums.DuplicateReviewStatus;
import com.hospital.quality.repository.DataQualityIssueRepository;
import com.hospital.quality.repository.DataQualityReportRepository;
import com.hospital.quality.repository.DuplicatePatientReviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataQualityDashboardServiceTest {
    @Mock DataQualityReportRepository reportRepository;
    @Mock DataQualityIssueRepository issueRepository;
    @Mock DuplicatePatientReviewRepository duplicateReviewRepository;
    @InjectMocks DataQualityDashboardService service;

    @Test
    void dashboardWithoutAssessmentReturnsEmptyMetricsAndReviewCounts() {
        when(reportRepository.findFirstByOrderByAssessedAtDesc()).thenReturn(Optional.empty());
        when(duplicateReviewRepository.countByStatus(any(DuplicateReviewStatus.class))).thenReturn(0L);

        var response = service.getDashboard();

        assertFalse(response.assessmentAvailable());
        assertEquals(0, response.issuesFound());
        assertEquals(0, response.qualityScore().compareTo(java.math.BigDecimal.ZERO));
        verifyNoInteractions(issueRepository);
    }
}
