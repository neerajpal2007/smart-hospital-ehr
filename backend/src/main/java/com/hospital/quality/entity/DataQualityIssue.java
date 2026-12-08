package com.hospital.quality.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "data_quality_issues", indexes = {
    @Index(name = "idx_quality_issue_report", columnList = "report_id"),
    @Index(name = "idx_quality_issue_resource", columnList = "resource_type, resource_id"),
    @Index(name = "idx_quality_issue_rule", columnList = "rule_code")
})
public class DataQualityIssue {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private DataQualityReport report;

    @Column(name = "resource_type", nullable = false, length = 40)
    private String resourceType;

    @Column(name = "resource_id", nullable = false, length = 36)
    private String resourceId;

    @Column(name = "rule_code", nullable = false, length = 80)
    private String ruleCode;

    @Column(nullable = false, length = 20)
    private String severity;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant detectedAt;

    protected DataQualityIssue() {}

    public DataQualityIssue(DataQualityReport report, String resourceType,
            String resourceId, String ruleCode, String severity, String description) {
        this.report = report;
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        this.ruleCode = ruleCode;
        this.severity = severity;
        this.description = description;
        this.detectedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getResourceType() { return resourceType; }
    public String getResourceId() { return resourceId; }
    public String getRuleCode() { return ruleCode; }
    public String getSeverity() { return severity; }
    public String getDescription() { return description; }
    public Instant getDetectedAt() { return detectedAt; }
}
