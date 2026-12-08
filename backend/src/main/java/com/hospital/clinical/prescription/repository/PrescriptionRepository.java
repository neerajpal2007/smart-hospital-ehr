package com.hospital.clinical.prescription.repository;

import com.hospital.clinical.prescription.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {
    List<Prescription> findAllByPatient_User_UsernameOrderByIssuedAtDesc(String username);
    List<Prescription> findAllByEncounter_IdOrderByIssuedAtDesc(UUID encounterId);
    Optional<Prescription> findByIdAndDoctor_User_Username(UUID id, String username);
}
