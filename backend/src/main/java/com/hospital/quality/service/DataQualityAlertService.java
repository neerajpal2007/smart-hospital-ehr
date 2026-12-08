package com.hospital.quality.service;

import com.hospital.quality.dto.DataQualityAlertResponse;
import com.hospital.quality.entity.DataQualityAlert;
import com.hospital.quality.enums.DataQualityAlertStatus;
import com.hospital.quality.repository.DataQualityAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DataQualityAlertService {

    private final DataQualityAlertRepository repository;

    @Transactional
    public void createAssessmentAlert(String reportId, long issueCount, double threshold) {
        if (issueCount < threshold) {
            return;
        }
        repository.save(new DataQualityAlert(
            reportId,
            issueCount >= threshold * 2 ? "HIGH" : "MEDIUM",
            "Data quality assessment requires attention",
            "Assessment " + reportId + " detected " + issueCount
                + " quality issues. Review the assessment report and its issues."
        ));
    }

    @Transactional(readOnly = true)
    public List<DataQualityAlertResponse> getAlerts(boolean openOnly) {
        List<DataQualityAlert> alerts = openOnly
            ? repository.findTop100ByStatusOrderByCreatedAtDesc(DataQualityAlertStatus.OPEN)
            : repository.findTop100ByOrderByCreatedAtDesc();
        return alerts.stream().map(this::toResponse).toList();
    }

    @Transactional
    public DataQualityAlertResponse acknowledge(UUID id, String username) {
        DataQualityAlert alert = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Data quality alert not found"
            ));
        alert.acknowledge(username);
        return toResponse(alert);
    }

    private DataQualityAlertResponse toResponse(DataQualityAlert alert) {
        return new DataQualityAlertResponse(
            alert.getId(), alert.getReportId(), alert.getSeverity(),
            alert.getTitle(), alert.getDescription(), alert.getStatus(),
            alert.getCreatedAt(), alert.getAcknowledgedAt(), alert.getAcknowledgedBy()
        );
    }
}
