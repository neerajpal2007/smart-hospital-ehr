package com.hospital.quality.service;

import com.hospital.quality.dto.DataQualityDashboardResponse;
import com.hospital.quality.entity.DataQualityReport;
import com.hospital.quality.enums.DuplicateReviewStatus;
import com.hospital.quality.repository.DataQualityIssueRepository;
import com.hospital.quality.repository.DataQualityReportRepository;
import com.hospital.quality.repository.DuplicatePatientReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DataQualityDashboardService {

    private final DataQualityReportRepository reportRepository;
    private final DataQualityIssueRepository issueRepository;
    private final DuplicatePatientReviewRepository duplicateReviewRepository;

    @Transactional(readOnly = true)
    public DataQualityDashboardResponse getDashboard() {
        var latest = reportRepository.findFirstByOrderByAssessedAtDesc();

        long open = duplicateReviewRepository.countByStatus(DuplicateReviewStatus.OPEN);
        long confirmed = duplicateReviewRepository.countByStatus(DuplicateReviewStatus.CONFIRMED_DUPLICATE);
        long rejected = duplicateReviewRepository.countByStatus(DuplicateReviewStatus.NOT_DUPLICATE);
        long escalated = duplicateReviewRepository.countByStatus(DuplicateReviewStatus.NEEDS_MANUAL_REVIEW);

        if (latest.isEmpty()) {
            return new DataQualityDashboardResponse(
                false, null, null, 0, 0, 0, 0, BigDecimal.ZERO,
                0, 0, 0, 0, open, confirmed, rejected, escalated
            );
        }

        DataQualityReport report = latest.get();
        return new DataQualityDashboardResponse(
            true,
            report.getId(),
            report.getAssessedAt(),
            report.getPatientsAssessed(),
            report.getDiagnosesAssessed(),
            report.getObservationsAssessed(),
            report.getIssuesFound(),
            report.getQualityScore(),
            issueRepository.countByReport_IdAndSeverity(report.getId(), "CRITICAL"),
            issueRepository.countByReport_IdAndSeverity(report.getId(), "HIGH"),
            issueRepository.countByReport_IdAndSeverity(report.getId(), "MEDIUM"),
            issueRepository.countByReport_IdAndSeverity(report.getId(), "LOW"),
            open,
            confirmed,
            rejected,
            escalated
        );
    }
}
