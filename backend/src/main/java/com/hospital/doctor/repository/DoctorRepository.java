
package com.hospital.doctor.repository;

import com.hospital.doctor.entity.Doctor;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    boolean existsByUser_Id(UUID userId);

    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);

    Optional<Doctor> findByUser_Username(String username);

    List<Doctor> findAllByActiveTrueOrderByUser_UsernameAsc();

    List<Doctor> findAllByDepartment_IdAndActiveTrue(UUID departmentId);

    List<Doctor> findAllBySpecializationContainingIgnoreCaseAndActiveTrue(
            String specialization);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Doctor d WHERE d.id = :id")
    Optional<Doctor> findByIdForUpdate(@Param("id") UUID id);
}
