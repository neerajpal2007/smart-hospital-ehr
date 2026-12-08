package com.hospital.quality.repository;

import com.hospital.quality.entity.DataQualityReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface DataQualityReportRepository extends JpaRepository<DataQualityReport, UUID> {
    Optional<DataQualityReport> findFirstByOrderByAssessedAtDesc();
}
