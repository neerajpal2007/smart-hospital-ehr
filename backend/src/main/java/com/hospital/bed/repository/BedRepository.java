package com.hospital.bed.repository;

import com.hospital.bed.entity.Bed;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BedRepository extends JpaRepository<Bed, UUID> {

    boolean existsByWard_IdAndBedNumberIgnoreCase(
        UUID wardId, String bedNumber
    );

    List<Bed> findAllByWard_IdOrderByBedNumberAsc(UUID wardId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Bed b WHERE b.id = :id")
    Optional<Bed> findByIdForUpdate(@Param("id") UUID id);
}