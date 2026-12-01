package com.hospital.clinical.allergy.repository;

import com.hospital.clinical.allergy.entity.PatientAllergy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PatientAllergyRepository extends JpaRepository<PatientAllergy, UUID> {
    List<PatientAllergy> findAllByPatient_User_UsernameOrderByCreatedAtDesc(String username);
    List<PatientAllergy> findAllByPatient_IdOrderByCreatedAtDesc(UUID patientId);
}
