
package com.hospital.department.service;

import com.hospital.department.dto.*;
import com.hospital.department.entity.Department;
import com.hospital.department.repository.DepartmentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        String code = request.code().trim().toUpperCase();
        String name = request.name().trim();

        if (repository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Department code already exists"
            );
        }

        if (repository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Department name already exists"
            );
        }

        Department department = new Department();
        department.setName(name);
        department.setCode(code);
        department.setDescription(request.description());

        if (request.active() != null) {
            department.setActive(request.active());
        }

        return toResponse(repository.save(department));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAll(boolean activeOnly) {
        List<Department> departments = activeOnly
            ? repository.findAllByActiveTrueOrderByNameAsc()
            : repository.findAll();

        return departments.stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getById(UUID id) {
        return toResponse(findDepartment(id));
    }

    @Transactional
    public DepartmentResponse update(
        UUID id,
        DepartmentRequest request
    ) {
        Department department = findDepartment(id);

        String name = request.name().trim();
        String code = request.code().trim().toUpperCase();

        repository.findAll().stream()
            .filter(d -> !d.getId().equals(id))
            .filter(d -> d.getName().equalsIgnoreCase(name))
            .findAny()
            .ifPresent(d -> {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Department name already exists"
                );
            });

        repository.findAll().stream()
            .filter(d -> !d.getId().equals(id))
            .filter(d -> d.getCode().equalsIgnoreCase(code))
            .findAny()
            .ifPresent(d -> {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Department code already exists"
                );
            });

        department.setName(name);
        department.setCode(code);
        department.setDescription(request.description());

        if (request.active() != null) {
            department.setActive(request.active());
        }

        return toResponse(repository.save(department));
    }

    private Department findDepartment(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Department not found"
            ));
    }

    private DepartmentResponse toResponse(Department d) {
        return new DepartmentResponse(
            d.getId(),
            d.getName(),
            d.getCode(),
            d.getDescription(),
            d.isActive(),
            d.getCreatedAt(),
            d.getUpdatedAt()
        );
    }
}
