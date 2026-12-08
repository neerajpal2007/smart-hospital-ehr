package com.hospital.quality.service;

import com.hospital.quality.dto.DataQualityReportResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduledDataQualityAssessment {

    private final DataQualityService dataQualityService;
    private final DataQualityAlertService alertService;

    @Value("${app.quality.alert-issue-threshold:10}")
    private long alertIssueThreshold;

    @Scheduled(
        cron = "${app.quality.schedule.cron:0 0 2 * * *}",
        zone = "${app.quality.schedule.zone:UTC}"
    )
    public void runDailyAssessment() {
        try {
            DataQualityReportResponse report = dataQualityService.runAssessment();
            alertService.createAssessmentAlert(
                report.id().toString(),
                report.issuesFound(),
                alertIssueThreshold
            );
            log.info("Scheduled data quality assessment completed. reportId={}, issues={}",
                report.id(), report.issuesFound());
        } catch (Exception exception) {
            log.error("Scheduled data quality assessment failed", exception);
        }
    }
}
