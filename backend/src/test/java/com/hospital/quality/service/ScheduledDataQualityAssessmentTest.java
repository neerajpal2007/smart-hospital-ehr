package com.hospital.quality.service;

import com.hospital.quality.dto.DataQualityReportResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduledDataQualityAssessmentTest {
    @Mock DataQualityService dataQualityService;
    @Mock DataQualityAlertService alertService;
    @InjectMocks ScheduledDataQualityAssessment scheduler;

    @Test
    void scheduledRunCreatesAlertFromAssessmentResult() {
        UUID reportId = UUID.randomUUID();
        when(dataQualityService.runAssessment()).thenReturn(
            new DataQualityReportResponse(
                reportId, Instant.now(), 10, 20, 30, 12, new BigDecimal("92.50")
            )
        );
        ReflectionTestUtils.setField(scheduler, "alertIssueThreshold", 10L);

        scheduler.runDailyAssessment();

        verify(alertService).createAssessmentAlert(reportId.toString(), 12, 10L);
    }

    @Test
    void scheduledRunHandlesAssessmentFailureWithoutAlert() {
        when(dataQualityService.runAssessment()).thenThrow(new IllegalStateException("test failure"));

        scheduler.runDailyAssessment();

        verifyNoInteractions(alertService);
    }
}
