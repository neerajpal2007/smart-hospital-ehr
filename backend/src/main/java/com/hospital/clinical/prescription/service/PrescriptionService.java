package com.hospital.clinical.prescription.service;

import com.hospital.clinical.prescription.dto.*;
import com.hospital.clinical.prescription.entity.*;
import com.hospital.clinical.prescription.enums.PrescriptionStatus;
import com.hospital.clinical.prescription.repository.PrescriptionRepository;
import com.hospital.doctor.entity.Doctor;
import com.hospital.encounter.entity.Encounter;
import com.hospital.encounter.enums.EncounterStatus;
import com.hospital.encounter.repository.EncounterRepository;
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
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final EncounterRepository encounterRepository;

    @Transactional
    public PrescriptionResponse create(
            UUID encounterId, PrescriptionCreateRequest request, String username) {
        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter not found"));

        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only prescribe during your own encounters");
        }
        if (!encounter.getDoctor().isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Inactive doctors cannot issue prescriptions");
        }
        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prescription can only be issued during an in-progress encounter");
        }

        Prescription prescription = new Prescription();
        prescription.setPatient(encounter.getPatient());
        prescription.setDoctor(encounter.getDoctor());
        prescription.setEncounter(encounter);
        prescription.setNotes(request.notes());

        for (PrescriptionItemRequest itemRequest : request.items()) {
            PrescriptionItem item = new PrescriptionItem();
            item.setMedicationName(itemRequest.medicationName().trim());
            item.setStrength(itemRequest.strength());
            item.setDoseInstruction(itemRequest.doseInstruction().trim());
            item.setRoute(itemRequest.route());
            item.setFrequency(itemRequest.frequency().trim());
            item.setDurationDays(itemRequest.durationDays());
            item.setQuantity(itemRequest.quantity());
            item.setInstructions(itemRequest.instructions());
            prescription.addItem(item);
        }

        return toResponse(prescriptionRepository.save(prescription));
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getMine(String username) {
        return prescriptionRepository.findAllByPatient_User_UsernameOrderByIssuedAtDesc(username)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getForEncounter(UUID encounterId, String username) {
        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter not found"));
        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view prescriptions for your own encounters");
        }
        return prescriptionRepository.findAllByEncounter_IdOrderByIssuedAtDesc(encounterId)
            .stream().map(this::toResponse).toList();
    }

    @Transactional
    public PrescriptionResponse cancel(
            UUID prescriptionId, PrescriptionCancelRequest request, String username) {
        Prescription prescription = prescriptionRepository
            .findByIdAndDoctor_User_Username(prescriptionId, username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prescription not found"));

        if (prescription.getStatus() == PrescriptionStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prescription is already cancelled");
        }

        prescription.setStatus(PrescriptionStatus.CANCELLED);
        prescription.setCancelledAt(Instant.now());
        prescription.setCancellationReason(request.reason().trim());
        return toResponse(prescriptionRepository.save(prescription));
    }

    private PrescriptionResponse toResponse(Prescription p) {
        Doctor doctor = p.getDoctor();
        List<PrescriptionResponse.PrescriptionItemResponse> items = p.getItems().stream()
            .map(i -> new PrescriptionResponse.PrescriptionItemResponse(
                i.getId(), i.getMedicationName(), i.getStrength(),
                i.getDoseInstruction(), i.getRoute(), i.getFrequency(),
                i.getDurationDays(), i.getQuantity(), i.getInstructions()))
            .toList();

        return new PrescriptionResponse(
            p.getId(),
            p.getPatient().getId(),
            p.getEncounter().getId(),
            doctor.getFirstName() + " " + doctor.getLastName(),
            p.getStatus(),
            p.getNotes(),
            p.getIssuedAt(),
            p.getCancelledAt(),
            p.getCancellationReason(),
            items
        );
    }
}
