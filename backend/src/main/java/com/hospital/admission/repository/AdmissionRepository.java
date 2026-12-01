package com.hospital.admission.repository;

import com.hospital.admission.entity.Admission;
import com.hospital.admission.enums.AdmissionStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AdmissionRepository
    extends JpaRepository<Admission, UUID> {

    boolean existsByPatient_IdAndStatus(
        UUID patientId,
        AdmissionStatus status
    );

    boolean existsByBed_IdAndStatus(
        UUID bedId,
        AdmissionStatus status
    );

    List<Admission> findAllByPatient_User_UsernameOrderByAdmissionDateTimeDesc(
        String username
    );

    List<Admission> findAllByAttendingDoctor_User_UsernameOrderByAdmissionDateTimeDesc(
        String username
    );

    List<Admission> findAllByOrderByAdmissionDateTimeDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Admission a WHERE a.id = :id")
    Optional<Admission> findByIdForUpdate(@Param("id") UUID id);
}