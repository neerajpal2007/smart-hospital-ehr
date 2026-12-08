package com.hospital.quality.service;

import com.hospital.quality.entity.DataQualityAlert;
import com.hospital.quality.enums.DataQualityAlertStatus;
import com.hospital.quality.repository.DataQualityAlertRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataQualityAlertServiceTest {
    @Mock DataQualityAlertRepository repository;
    @InjectMocks DataQualityAlertService service;

    @Test
    void doesNotCreateAlertBelowThreshold() {
        service.createAssessmentAlert("report-1", 9, 10);
        verify(repository, never()).save(any());
    }

    @Test
    void createsHighSeverityAlertAtTwiceThreshold() {
        when(repository.save(any(DataQualityAlert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.createAssessmentAlert("report-2", 20, 10);

        var captor = org.mockito.ArgumentCaptor.forClass(DataQualityAlert.class);
        verify(repository).save(captor.capture());
        assertEquals("HIGH", captor.getValue().getSeverity());
        assertEquals("report-2", captor.getValue().getReportId());
    }

    @Test
    void acknowledgeReturnsNotFoundForUnknownAlert() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.acknowledge(id, "admin")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void acknowledgeRecordsAdminAndStatus() {
        UUID id = UUID.randomUUID();
        DataQualityAlert alert = new DataQualityAlert("report-3", "MEDIUM", "Review", "Details");
        when(repository.findById(id)).thenReturn(Optional.of(alert));

        var response = service.acknowledge(id, "admin1");

        assertEquals(DataQualityAlertStatus.ACKNOWLEDGED, response.status());
        assertEquals("admin1", response.acknowledgedBy());
        assertNotNull(response.acknowledgedAt());
    }
}
