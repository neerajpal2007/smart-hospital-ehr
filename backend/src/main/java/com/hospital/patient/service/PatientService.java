
package com.hospital.patient.service;

import com.hospital.patient.dto.*;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.user.entity.User;
import com.hospital.user.repository.UserRepository;
import com.hospital.user.enums.Role;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientService(
        PatientRepository patientRepository,
        UserRepository userRepository
    ) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PatientResponse createForCurrentUser(
        PatientCreateRequest request,
        String username
    ) {
        User user = getUserByUsername(username);
        return createProfile(request, user);
    }

    @Transactional
    public PatientResponse createForUser(
        PatientCreateRequest request
    ) {
        if (request.userId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "userId is required when staff creates a patient profile"
            );
        }

        User user = userRepository.findById(request.userId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
            ));

        return createProfile(request, user);
    }

    private PatientResponse createProfile(
        PatientCreateRequest request,
        User user
    ) {
        if (user.getRole() != Role.PATIENT) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A patient profile can only be linked to a PATIENT account"
            );
        }

        if (patientRepository.existsByUser_Id(user.getId())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Patient profile already exists"
            );
        }

        Patient patient = new Patient();
        patient.setUser(user);

        // UUID-based MRN generation. Database unique constraint
        // remains the final protection against duplicate values.
        patient.setMedicalRecordNumber(
            "PAT-" + UUID.randomUUID().toString().toUpperCase()
        );

        applyCreateRequest(patient, request);

        return toResponse(patientRepository.save(patient));
    }

    @Transactional(readOnly = true)
    public PatientResponse getMyProfile(String username) {
        Patient patient = patientRepository
            .findByUser_Username(username)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Patient profile not found"
            ));

        return toResponse(patient);
    }

    @Transactional(readOnly = true)
    public PatientResponse getById(UUID id) {
        Patient patient = getPatient(id);
        return toResponse(patient);
    }

    @Transactional
    public PatientResponse update(
        UUID id,
        PatientUpdateRequest request
    ) {
        Patient patient = getPatient(id);

        patient.setFirstName(request.firstName().trim());
        patient.setLastName(request.lastName().trim());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        patient.setPhone(request.phone());
        patient.setAddress(request.address());
        patient.setEmergencyContactName(request.emergencyContactName());
        patient.setEmergencyContactPhone(request.emergencyContactPhone());

        return toResponse(patientRepository.save(patient));
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
            ));
    }

    private Patient getPatient(UUID id) {
        return patientRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Patient not found"
            ));
    }

    private void applyCreateRequest(
        Patient patient,
        PatientCreateRequest request
    ) {
        patient.setFirstName(request.firstName().trim());
        patient.setLastName(request.lastName().trim());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        patient.setPhone(request.phone());
        patient.setAddress(request.address());
        patient.setEmergencyContactName(request.emergencyContactName());
        patient.setEmergencyContactPhone(request.emergencyContactPhone());
    }

    private PatientResponse toResponse(Patient patient) {
        User user = patient.getUser();

        return new PatientResponse(
            patient.getId(),
            patient.getMedicalRecordNumber(),
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            patient.getFirstName(),
            patient.getLastName(),
            patient.getDateOfBirth(),
            patient.getGender(),
            patient.getPhone(),
            patient.getAddress(),
            patient.getEmergencyContactName(),
            patient.getEmergencyContactPhone(),
            patient.getCreatedAt(),
            patient.getUpdatedAt()
        );
    }
}
