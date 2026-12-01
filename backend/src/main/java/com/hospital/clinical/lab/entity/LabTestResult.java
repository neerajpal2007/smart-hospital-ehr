package com.hospital.clinical.lab.entity;

import com.hospital.clinical.lab.enums.LabTestStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "lab_test_results", indexes = {
    @Index(name = "idx_lab_test_order", columnList = "lab_order_id")
})
public class LabTestResult {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lab_order_id", nullable = false)
    private LabOrder labOrder;

    @Column(name = "test_name", nullable = false, length = 180)
    private String testName;

    @Column(nullable = false, length = 100)
    private String specimen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LabTestStatus status = LabTestStatus.PENDING;

    @Column(name = "result_value", length = 500)
    private String resultValue;

    @Column(length = 80)
    private String unit;

    @Column(name = "reference_range", length = 180)
    private String referenceRange;

    @Column(name = "abnormal_flag", length = 30)
    private String abnormalFlag;

    @Column(length = 1500)
    private String resultNotes;

    private Instant resultedAt;

    public UUID getId() { return id; }
    public LabOrder getLabOrder() { return labOrder; }
    public void setLabOrder(LabOrder v) { labOrder = v; }
    public String getTestName() { return testName; }
    public void setTestName(String v) { testName = v; }
    public String getSpecimen() { return specimen; }
    public void setSpecimen(String v) { specimen = v; }
    public LabTestStatus getStatus() { return status; }
    public void setStatus(LabTestStatus v) { status = v; }
    public String getResultValue() { return resultValue; }
    public void setResultValue(String v) { resultValue = v; }
    public String getUnit() { return unit; }
    public void setUnit(String v) { unit = v; }
    public String getReferenceRange() { return referenceRange; }
    public void setReferenceRange(String v) { referenceRange = v; }
    public String getAbnormalFlag() { return abnormalFlag; }
    public void setAbnormalFlag(String v) { abnormalFlag = v; }
    public String getResultNotes() { return resultNotes; }
    public void setResultNotes(String v) { resultNotes = v; }
    public Instant getResultedAt() { return resultedAt; }
    public void setResultedAt(Instant v) { resultedAt = v; }
}
