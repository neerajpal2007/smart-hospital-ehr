package com.hospital.clinical.observation.repository;

import com.hospital.clinical.observation.entity.Observation;
import com.hospital.clinical.observation.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ObservationRepository
        extends JpaRepository<Observation, UUID> {

    List<Observation> findAllByEncounter_IdOrderByMeasuredAtDesc(
        UUID encounterId
    );

    List<Observation>
        findAllByEncounter_Patient_User_UsernameOrderByMeasuredAtDesc(
            String username
        );

    Optional<Observation>
        findFirstByEncounter_IdAndTypeAndSourceOrderByMeasuredAtDesc(
            UUID encounterId,
            ObservationType type,
            ObservationSource source
        );
}