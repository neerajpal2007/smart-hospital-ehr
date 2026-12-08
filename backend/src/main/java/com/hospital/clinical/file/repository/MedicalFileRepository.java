package com.hospital.clinical.file.repository;

import com.hospital.clinical.file.entity.MedicalFile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface MedicalFileRepository extends JpaRepository<MedicalFile, UUID> {
    List<MedicalFile> findAllByPatient_User_UsernameOrderByUploadedAtDesc(String username);
    List<MedicalFile> findAllByEncounter_IdOrderByUploadedAtDesc(UUID encounterId);
}
