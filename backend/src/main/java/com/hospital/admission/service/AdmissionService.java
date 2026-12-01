package com.hospital.admission.service;

import com.hospital.admission.dto.*;
import com.hospital.admission.entity.Admission;
import com.hospital.admission.enums.AdmissionStatus;
import com.hospital.admission.repository.AdmissionRepository;

import com.hospital.bed.entity.Bed;
import com.hospital.bed.enums.BedStatus;
import com.hospital.bed.repository.BedRepository;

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
public class AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final BedRepository bedRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AdmissionService(
        AdmissionRepository admissionRepository,
        BedRepository bedRepository,
        PatientRepository patientRepository,
        DoctorRepository doctorRepository
    ) {
        this.admissionRepository = admissionRepository;
        this.bedRepository = bedRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public AdmissionResponse admit(AdmissionCreateRequest request) {

        // Lock order: bed first, then patient.
        Bed bed = bedRepository.findByIdForUpdate(request.bedId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Bed not found"
            ));

        Patient patient = patientRepository.findByIdForUpdate(request.patientId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Patient not found"
            ));

        Doctor doctor = doctorRepository.findById(request.doctorId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Doctor not found"
            ));

        if (!bed.getWard().isActive()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "The selected ward is inactive"
            );
        }

        if (bed.getStatus() != BedStatus.AVAILABLE) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "The selected bed is not available"
            );
        }

        if (!doctor.isActive() || !doctor.getDepartment().isActive()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "The selected doctor is inactive"
            );
        }

        if (admissionRepository.existsByPatient_IdAndStatus(
            patient.getId(), AdmissionStatus.ADMITTED
        )) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Patient already has an active admission"
            );
        }

        if (admissionRepository.existsByBed_IdAndStatus(
            bed.getId(), AdmissionStatus.ADMITTED
        )) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Bed already has an active admission"
            );
        }

        Admission admission = new Admission();
        admission.setPatient(patient);
        admission.setAttendingDoctor(doctor);
        admission.setBed(bed);
        admission.setAdmissionDateTime(Instant.now());
        admission.setAdmissionReason(request.admissionReason().trim());
        admission.setDiagnosisSummary(request.diagnosisSummary());
        admission.setStatus(AdmissionStatus.ADMITTED);

        bed.setStatus(BedStatus.OCCUPIED);

        Admission saved = admissionRepository.save(admission);
        bedRepository.save(bed);

        return toResponse(saved);
    }

    @Transactional
    public AdmissionResponse discharge(UUID admissionId, String username,
                                       boolean doctorAction) {

        Admission admission = admissionRepository.findByIdForUpdate(admissionId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Admission not found"
            ));

        if (doctorAction &&
            !admission.getAttendingDoctor().getUser()
                .getUsername().equals(username)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You can only discharge patients assigned to you"
            );
        }

        if (admission.getStatus() != AdmissionStatus.ADMITTED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "This admission is not currently active"
            );
        }

        Bed bed = bedRepository.findByIdForUpdate(
            admission.getBed().getId()
        ).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Admission bed not found"
        ));

        admission.setStatus(AdmissionStatus.DISCHARGED);
        admission.setDischargeDateTime(Instant.now());
        bed.setStatus(BedStatus.AVAILABLE);

        bedRepository.save(bed);
        return toResponse(admissionRepository.save(admission));
    }

    @Transactional(readOnly = true)
    public List<AdmissionResponse> getMyAdmissions(String username) {
        return admissionRepository
            .findAllByPatient_User_UsernameOrderByAdmissionDateTimeDesc(username)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<AdmissionResponse> getDoctorAdmissions(String username) {
        return admissionRepository
            .findAllByAttendingDoctor_User_UsernameOrderByAdmissionDateTimeDesc(
                username
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<AdmissionResponse> getAllAdmissions() {
        return admissionRepository.findAllByOrderByAdmissionDateTimeDesc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private AdmissionResponse toResponse(Admission admission) {

        Patient patient = admission.getPatient();
        Doctor doctor = admission.getAttendingDoctor();
        Bed bed = admission.getBed();

        return new AdmissionResponse(
            admission.getId(),
            patient.getId(),
            patient.getFirstName() + " " + patient.getLastName(),
            patient.getMedicalRecordNumber(),
            doctor.getId(),
            doctor.getFirstName() + " " + doctor.getLastName(),
            bed.getWard().getId(),
            bed.getWard().getName(),
            bed.getId(),
            bed.getBedNumber(),
            admission.getAdmissionDateTime(),
            admission.getDischargeDateTime(),
            admission.getAdmissionReason(),
            admission.getDiagnosisSummary(),
            admission.getStatus(),
            admission.getCreatedAt()
        );
    }
}