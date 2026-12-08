package com.hospital.quality.repository;

import com.hospital.quality.entity.DataQualityAlert;
import com.hospital.quality.enums.DataQualityAlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DataQualityAlertRepository extends JpaRepository<DataQualityAlert, UUID> {
    List<DataQualityAlert> findTop100ByOrderByCreatedAtDesc();
    List<DataQualityAlert> findTop100ByStatusOrderByCreatedAtDesc(DataQualityAlertStatus status);
}
