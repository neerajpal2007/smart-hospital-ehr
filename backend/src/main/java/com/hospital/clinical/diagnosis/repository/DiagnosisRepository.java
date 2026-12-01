package com.hospital.clinical.diagnosis.repository;

import com.hospital.clinical.diagnosis.entity.Diagnosis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DiagnosisRepository
        extends JpaRepository<Diagnosis, UUID> {

    List<Diagnosis> findAllByEncounter_IdOrderByRecordedAtDesc(
        UUID encounterId
    );

    List<Diagnosis>
        findAllByEncounter_Patient_User_UsernameOrderByRecordedAtDesc(
            String username
        );
}