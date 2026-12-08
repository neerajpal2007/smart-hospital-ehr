package com.hospital.quality.entity;

import com.hospital.quality.enums.QualityRuleCategory;
import com.hospital.quality.enums.QualityRuleSeverity;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "data_quality_rules",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_quality_rule_code",
        columnNames = "rule_code"
    )
)
public class QualityRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "rule_code", nullable = false, unique = true, length = 100)
    private String ruleCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private QualityRuleCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QualityRuleSeverity severity;

    @Column(name = "resource_type", nullable = false, length = 40)
    private String resourceType;

    @Column(nullable = false)
    private boolean enabled = true;

    @Version
    private Long version;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected QualityRule() {
    }

    public QualityRule(
        String ruleCode,
        String name,
        String description,
        QualityRuleCategory category,
        QualityRuleSeverity severity,
        String resourceType
    ) {
        this.ruleCode = ruleCode;
        this.name = name;
        this.description = description;
        this.category = category;
        this.severity = severity;
        this.resourceType = resourceType;
        this.enabled = true;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getRuleCode() { return ruleCode; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public QualityRuleCategory getCategory() { return category; }
    public QualityRuleSeverity getSeverity() { return severity; }
    public String getResourceType() { return resourceType; }
    public boolean isEnabled() { return enabled; }
    public Long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void update(
        String name,
        String description,
        QualityRuleCategory category,
        QualityRuleSeverity severity,
        String resourceType,
        boolean enabled
    ) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.severity = severity;
        this.resourceType = resourceType;
        this.enabled = enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
