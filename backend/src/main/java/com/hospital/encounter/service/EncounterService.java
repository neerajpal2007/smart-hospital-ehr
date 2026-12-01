package com.hospital.encounter.service;

import com.hospital.encounter.dto.*;
import com.hospital.encounter.entity.Encounter;
import com.hospital.encounter.enums.EncounterStatus;
import com.hospital.encounter.repository.EncounterRepository;

import com.hospital.doctor.entity.Doctor;
import com.hospital.doctor.repository.DoctorRepository;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class EncounterService {

    private final EncounterRepository encounterRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public EncounterService(
        EncounterRepository encounterRepository,
        PatientRepository patientRepository,
        DoctorRepository doctorRepository
    ) {
        this.encounterRepository = encounterRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public EncounterResponse create(
        EncounterCreateRequest request,
        String username
    ) {
        Patient patient = patientRepository.findById(request.patientId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Patient not found"
            ));

        Doctor doctor = doctorRepository.findByUser_Username(username)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Doctor profile not found"
            ));

        if (!doctor.isActive() || !doctor.getDepartment().isActive()) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Doctor account or department is inactive"
            );
        }

        Encounter encounter = new Encounter();
        encounter.setPatient(patient);
        encounter.setDoctor(doctor);
        encounter.setType(request.type());
        encounter.setChiefComplaint(request.chiefComplaint());
        encounter.setStatus(EncounterStatus.IN_PROGRESS);
        encounter.setStartedAt(Instant.now());

        return toResponse(encounterRepository.save(encounter));
    }

    @Transactional
    public EncounterResponse update(
        UUID encounterId,
        EncounterUpdateRequest request,
        String username
    ) {
        Encounter encounter = getLockedEncounter(encounterId);
        verifyDoctorOwnership(encounter, username);
        ensureInProgress(encounter);

        encounter.setChiefComplaint(request.chiefComplaint());
        encounter.setClinicalNotes(request.clinicalNotes());

        return toResponse(encounterRepository.save(encounter));
    }

    @Transactional
    public EncounterResponse complete(UUID encounterId, String username) {

        Encounter encounter = getLockedEncounter(encounterId);
        verifyDoctorOwnership(encounter, username);
        ensureInProgress(encounter);

        encounter.setStatus(EncounterStatus.COMPLETED);
        encounter.setEndedAt(Instant.now());

        return toResponse(encounterRepository.save(encounter));
    }

    @Transactional(readOnly = true)
    public List<EncounterResponse> getMyEncounters(String username) {
        return encounterRepository
            .findAllByPatient_User_UsernameOrderByStartedAtDesc(username)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<EncounterResponse> getDoctorEncounters(String username) {
        return encounterRepository
            .findAllByDoctor_User_UsernameOrderByStartedAtDesc(username)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<EncounterResponse> getAll() {
        return encounterRepository.findAllByOrderByStartedAtDesc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public EncounterResponse getById(UUID id) {
        Encounter encounter = encounterRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Encounter not found"
            ));
        return toResponse(encounter);
    }

    private Encounter getLockedEncounter(UUID id) {
        return encounterRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Encounter not found"
            ));
    }

    private void verifyDoctorOwnership(Encounter encounter, String username) {
        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You can only modify encounters assigned to you"
            );
        }
    }

    private void ensureInProgress(Encounter encounter) {
        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Only encounters in progress can be modified"
            );
        }
    }

    private EncounterResponse toResponse(Encounter encounter) {
        Patient patient = encounter.getPatient();
        Doctor doctor = encounter.getDoctor();

        return new EncounterResponse(
            encounter.getId(),
            patient.getId(),
            patient.getFirstName() + " " + patient.getLastName(),
            patient.getMedicalRecordNumber(),
            doctor.getId(),
            doctor.getFirstName() + " " + doctor.getLastName(),
            encounter.getType(),
            encounter.getStatus(),
            encounter.getChiefComplaint(),
            encounter.getClinicalNotes(),
            encounter.getStartedAt(),
            encounter.getEndedAt()
        );
    }
}