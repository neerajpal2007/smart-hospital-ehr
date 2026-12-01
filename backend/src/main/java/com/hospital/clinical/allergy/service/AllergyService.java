package com.hospital.clinical.allergy.service;

import com.hospital.clinical.allergy.dto.*;
import com.hospital.clinical.allergy.entity.PatientAllergy;
import com.hospital.clinical.allergy.enums.AllergyStatus;
import com.hospital.clinical.allergy.repository.PatientAllergyRepository;
import com.hospital.encounter.entity.Encounter;
import com.hospital.encounter.enums.EncounterStatus;
import com.hospital.encounter.repository.EncounterRepository;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AllergyService {

    private final PatientAllergyRepository allergyRepository;
    private final PatientRepository patientRepository;
    private final EncounterRepository encounterRepository;

    @Transactional
    public AllergyResponse reportForSelf(AllergyCreateRequest request, String username) {
        Patient patient = patientRepository.findByUser_Username(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient profile not found"));

        PatientAllergy allergy = build(request, patient, patient.getUser(), null);
        allergy.setStatus(AllergyStatus.REPORTED);
        return toResponse(allergyRepository.save(allergy));
    }

    @Transactional
    public AllergyResponse recordDuringEncounter(
            UUID encounterId, AllergyCreateRequest request, String username) {
        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter not found"));

        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only record allergies during your own encounters");
        }
        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Allergies can only be added to an in-progress encounter");
        }

        PatientAllergy allergy = build(request, encounter.getPatient(), encounter.getDoctor().getUser(), encounter);
        allergy.setStatus(AllergyStatus.VERIFIED);
        allergy.setVerifiedBy(encounter.getDoctor().getUser());
        allergy.setVerifiedAt(Instant.now());
        return toResponse(allergyRepository.save(allergy));
    }

    @Transactional(readOnly = true)
    public List<AllergyResponse> getMine(String username) {
        return allergyRepository.findAllByPatient_User_UsernameOrderByCreatedAtDesc(username)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AllergyResponse> getForPatient(UUID patientId) {
        return allergyRepository.findAllByPatient_IdOrderByCreatedAtDesc(patientId)
            .stream().map(this::toResponse).toList();
    }


    @Transactional(readOnly = true)
    public List<AllergyResponse> getForEncounter(UUID encounterId, String username) {
        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter not found"));
        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view allergies for your own encounters");
        }
        return allergyRepository.findAllByPatient_IdOrderByCreatedAtDesc(encounter.getPatient().getId())
            .stream().map(this::toResponse).toList();
    }

    @Transactional
    public AllergyResponse verify(UUID allergyId, String username) {
        PatientAllergy allergy = allergyRepository.findById(allergyId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Allergy record not found"));

        boolean hasTreatedPatient = encounterRepository
            .existsByPatient_IdAndDoctor_User_Username(allergy.getPatient().getId(), username);

        if (!hasTreatedPatient) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You must have an encounter with this patient before verifying the allergy");
        }
        if (allergy.getStatus() == AllergyStatus.ENTERED_IN_ERROR) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An entered-in-error record cannot be verified");
        }

        allergy.setStatus(AllergyStatus.VERIFIED);
        allergy.setVerifiedBy(findDoctorUser(allergy, username));
        allergy.setVerifiedAt(Instant.now());
        return toResponse(allergyRepository.save(allergy));
    }

    private User findDoctorUser(PatientAllergy allergy, String username) {
        return encounterRepository.findAllByPatient_User_UsernameOrderByStartedAtDesc(
                allergy.getPatient().getUser().getUsername())
            .stream()
            .filter(e -> e.getDoctor().getUser().getUsername().equals(username))
            .findFirst()
            .map(e -> e.getDoctor().getUser())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Doctor is not associated with this patient"));
    }

    private PatientAllergy build(
            AllergyCreateRequest request, Patient patient, User recordedBy, Encounter encounter) {
        PatientAllergy allergy = new PatientAllergy();
        allergy.setPatient(patient);
        allergy.setRecordedBy(recordedBy);
        allergy.setRecordedDuringEncounter(encounter);
        allergy.setAllergen(request.allergen().trim());
        allergy.setCategory(request.category());
        allergy.setReaction(request.reaction());
        allergy.setSeverity(request.severity());
        allergy.setOnsetDate(request.onsetDate());
        allergy.setNotes(request.notes());
        return allergy;
    }

    private AllergyResponse toResponse(PatientAllergy a) {
        return new AllergyResponse(
            a.getId(),
            a.getPatient().getId(),
            a.getAllergen(),
            a.getCategory(),
            a.getReaction(),
            a.getSeverity(),
            a.getStatus(),
            a.getOnsetDate(),
            a.getNotes(),
            a.getRecordedBy().getUsername(),
            a.getVerifiedBy() == null ? null : a.getVerifiedBy().getUsername(),
            a.getCreatedAt(),
            a.getVerifiedAt()
        );
    }
}
