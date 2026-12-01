package com.hospital.clinical.diagnosis.service;

import com.hospital.clinical.diagnosis.dto.*;
import com.hospital.clinical.diagnosis.entity.Diagnosis;
import com.hospital.clinical.diagnosis.enums.DiagnosisStatus;
import com.hospital.clinical.diagnosis.repository.DiagnosisRepository;
import com.hospital.encounter.entity.Encounter;
import com.hospital.encounter.enums.EncounterStatus;
import com.hospital.encounter.repository.EncounterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DiagnosisService {

    private final DiagnosisRepository diagnosisRepository;
    private final EncounterRepository encounterRepository;

    @Transactional
    public DiagnosisResponse create(
            UUID encounterId,
            DiagnosisCreateRequest request,
            String username) {

        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Encounter not found"
            ));

        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You can only add diagnoses to your own encounters"
            );
        }

        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Diagnoses can only be added to an in-progress encounter"
            );
        }

        Diagnosis diagnosis = Diagnosis.builder()
            .encounter(encounter)
            .codeSystem(request.codeSystem().trim())
            .code(request.code().trim())
            .displayName(request.displayName().trim())
            .type(request.type())
            .status(DiagnosisStatus.ACTIVE)
            .notes(request.notes())
            .build();

        return toResponse(diagnosisRepository.save(diagnosis));
    }

    @Transactional(readOnly = true)
    public List<DiagnosisResponse> getByEncounter(UUID encounterId) {
        if (!encounterRepository.existsById(encounterId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Encounter not found"
            );
        }

        return diagnosisRepository
            .findAllByEncounter_IdOrderByRecordedAtDesc(encounterId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DiagnosisResponse> getMyDiagnoses(String username) {
        return diagnosisRepository
            .findAllByEncounter_Patient_User_UsernameOrderByRecordedAtDesc(
                username
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private DiagnosisResponse toResponse(Diagnosis d) {
        return new DiagnosisResponse(
            d.getId(),
            d.getEncounter().getId(),
            d.getCodeSystem(),
            d.getCode(),
            d.getDisplayName(),
            d.getType(),
            d.getStatus(),
            d.getNotes(),
            d.getRecordedAt()
        );
    }
}