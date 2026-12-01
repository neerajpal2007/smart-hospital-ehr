package com.hospital.ward.service;

import com.hospital.ward.dto.*;
import com.hospital.ward.entity.Ward;
import com.hospital.ward.repository.WardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class WardService {

    private final WardRepository wardRepository;

    public WardService(WardRepository wardRepository) {
        this.wardRepository = wardRepository;
    }

    @Transactional
    public WardResponse create(WardCreateRequest request) {

        if (wardRepository.existsByCodeIgnoreCase(request.code())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Ward code already exists"
            );
        }

        Ward ward = new Ward();
        ward.setCode(request.code().trim().toUpperCase());
        ward.setName(request.name().trim());
        ward.setType(request.type());
        ward.setFloorNumber(request.floorNumber());

        return toResponse(wardRepository.save(ward));
    }

    @Transactional(readOnly = true)
    public List<WardResponse> getAll() {
        return wardRepository.findAllByActiveTrueOrderByNameAsc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public WardResponse getById(java.util.UUID id) {
        return toResponse(wardRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Ward not found"
            )));
    }

    private WardResponse toResponse(Ward ward) {
        return new WardResponse(
            ward.getId(),
            ward.getCode(),
            ward.getName(),
            ward.getType(),
            ward.getFloorNumber(),
            ward.isActive(),
            ward.getCreatedAt()
        );
    }
}