package com.hospital.ward.repository;

import com.hospital.ward.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WardRepository extends JpaRepository<Ward, UUID> {

    boolean existsByCodeIgnoreCase(String code);

    List<Ward> findAllByActiveTrueOrderByNameAsc();
}