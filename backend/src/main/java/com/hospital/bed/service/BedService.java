package com.hospital.bed.service;

import com.hospital.bed.dto.*;
import com.hospital.bed.entity.Bed;
import com.hospital.bed.enums.BedStatus;
import com.hospital.bed.repository.BedRepository;
import com.hospital.ward.entity.Ward;
import com.hospital.ward.repository.WardRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class BedService {

    private final BedRepository bedRepository;
    private final WardRepository wardRepository;

    public BedService(
        BedRepository bedRepository,
        WardRepository wardRepository
    ) {
        this.bedRepository = bedRepository;
        this.wardRepository = wardRepository;
    }

    @Transactional
    public BedResponse create(BedCreateRequest request) {

        Ward ward = wardRepository.findById(request.wardId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Ward not found"
            ));

        if (!ward.isActive()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Cannot add a bed to an inactive ward"
            );
        }

        String bedNumber = request.bedNumber().trim();

        if (bedRepository.existsByWard_IdAndBedNumberIgnoreCase(
            request.wardId(), bedNumber
        )) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Bed number already exists in this ward"
            );
        }

        Bed bed = new Bed();
        bed.setWard(ward);
        bed.setBedNumber(bedNumber);
        bed.setStatus(BedStatus.AVAILABLE);

        return toResponse(bedRepository.save(bed));
    }

    @Transactional(readOnly = true)
    public List<BedResponse> getByWard(UUID wardId) {

        if (!wardRepository.existsById(wardId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Ward not found"
            );
        }

        return bedRepository.findAllByWard_IdOrderByBedNumberAsc(wardId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public BedResponse updateStatus(UUID bedId, BedStatus newStatus) {

        Bed bed = bedRepository.findByIdForUpdate(bedId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Bed not found"
            ));

        if (bed.getStatus() == BedStatus.OCCUPIED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "An occupied bed can only be released through discharge"
            );
        }

        if (newStatus == BedStatus.OCCUPIED) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Use the admission process to occupy a bed"
            );
        }

        bed.setStatus(newStatus);
        return toResponse(bedRepository.save(bed));
    }

    private BedResponse toResponse(Bed bed) {
        return new BedResponse(
            bed.getId(),
            bed.getWard().getId(),
            bed.getWard().getName(),
            bed.getBedNumber(),
            bed.getStatus(),
            bed.getCreatedAt()
        );
    }
}