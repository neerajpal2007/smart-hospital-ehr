package com.hospital.encounter.repository;

import com.hospital.encounter.entity.Encounter;
import com.hospital.encounter.enums.EncounterStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EncounterRepository extends JpaRepository<Encounter, UUID> {

    List<Encounter> findAllByPatient_User_UsernameOrderByStartedAtDesc(
        String username
    );

    List<Encounter> findAllByDoctor_User_UsernameOrderByStartedAtDesc(
        String username
    );

    List<Encounter> findAllByOrderByStartedAtDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Encounter e WHERE e.id = :id")
    Optional<Encounter> findByIdForUpdate(@Param("id") UUID id);

    boolean existsByPatient_IdAndDoctor_User_Username(UUID patientId, String username);

    boolean existsByPatient_IdAndStatus(
        UUID patientId,
        EncounterStatus status
    );
}