
package com.hospital.department.repository;

import com.hospital.department.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DepartmentRepository
    extends JpaRepository<Department, UUID> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByNameIgnoreCase(String name);

    List<Department> findAllByActiveTrueOrderByNameAsc();
}
