package com.hospital.clinical.lab.dto;

import com.hospital.clinical.lab.enums.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LabOrderResponse(
    UUID id,
    UUID patientId,
    UUID encounterId,
    String doctorName,
    LabOrderStatus status,
    String clinicalIndication,
    Instant orderedAt,
    Instant sampleCollectedAt,
    Instant completedAt,
    Instant reviewedAt,
    String reviewNotes,
    List<LabTestResponse> tests
) {
    public record LabTestResponse(
        UUID id,
        String testName,
        String specimen,
        LabTestStatus status,
        String resultValue,
        String unit,
        String referenceRange,
        String abnormalFlag,
        String resultNotes,
        Instant resultedAt
    ) {}
}
