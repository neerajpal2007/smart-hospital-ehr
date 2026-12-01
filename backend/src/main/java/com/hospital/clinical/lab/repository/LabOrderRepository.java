package com.hospital.clinical.lab.repository;

import com.hospital.clinical.lab.entity.LabOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LabOrderRepository extends JpaRepository<LabOrder, UUID> {
    List<LabOrder> findAllByPatient_User_UsernameOrderByOrderedAtDesc(String username);
    List<LabOrder> findAllByEncounter_IdOrderByOrderedAtDesc(UUID encounterId);
    Optional<LabOrder> findByIdAndDoctor_User_Username(UUID id, String username);
}
