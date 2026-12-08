package com.hospital.quality.repository;

import com.hospital.quality.entity.DataQualityIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DataQualityIssueRepository extends JpaRepository<DataQualityIssue, UUID> {
    List<DataQualityIssue> findAllByReport_IdOrderByDetectedAtDesc(UUID reportId);

    long countByReport_IdAndSeverity(UUID reportId, String severity);
}
