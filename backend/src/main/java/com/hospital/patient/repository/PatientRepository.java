
package com.hospital.patient.repository;

import com.hospital.patient.entity.Patient;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByUser_Username(String username);

    Optional<Patient> findByMedicalRecordNumber(String medicalRecordNumber);

    boolean existsByUser_Id(UUID userId);

    boolean existsByMedicalRecordNumber(String medicalRecordNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Patient p WHERE p.id = :id")
    Optional<Patient> findByIdForUpdate(@Param("id") UUID id);
}
