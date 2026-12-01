package com.hospital.clinical.lab.service;

import com.hospital.clinical.lab.dto.*;
import com.hospital.clinical.lab.entity.*;
import com.hospital.clinical.lab.enums.*;
import com.hospital.clinical.lab.repository.LabOrderRepository;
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
public class LabOrderService {
    private final LabOrderRepository labOrderRepository;
    private final EncounterRepository encounterRepository;

    @Transactional
    public LabOrderResponse create(UUID encounterId, LabOrderCreateRequest request, String username) {
        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter not found"));
        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only order tests during your own encounters");
        }
        if (!encounter.getDoctor().isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Inactive doctors cannot order laboratory tests");
        }
        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tests can only be ordered during an in-progress encounter");
        }

        LabOrder order = new LabOrder();
        order.setPatient(encounter.getPatient());
        order.setDoctor(encounter.getDoctor());
        order.setEncounter(encounter);
        order.setClinicalIndication(request.clinicalIndication());
        for (LabTestRequest testRequest : request.tests()) {
            LabTestResult test = new LabTestResult();
            test.setTestName(testRequest.testName().trim());
            test.setSpecimen(testRequest.specimen().trim());
            order.addTest(test);
        }
        return toResponse(labOrderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getMine(String username) {
        return labOrderRepository.findAllByPatient_User_UsernameOrderByOrderedAtDesc(username)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getForEncounter(UUID encounterId, String username) {
        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter not found"));
        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view lab orders for your own encounters");
        }
        return labOrderRepository.findAllByEncounter_IdOrderByOrderedAtDesc(encounterId)
            .stream().map(this::toResponse).toList();
    }

    @Transactional
    public LabOrderResponse markSampleCollected(UUID orderId) {
        LabOrder order = getOrder(orderId);
        if (order.getStatus() != LabOrderStatus.ORDERED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sample can only be collected for an ordered request");
        }
        order.setStatus(LabOrderStatus.SAMPLE_COLLECTED);
        order.setSampleCollectedAt(Instant.now());
        return toResponse(labOrderRepository.save(order));
    }

    @Transactional
    public LabOrderResponse recordResult(UUID orderId, UUID testId, LabResultUpdateRequest request) {
        LabOrder order = getOrder(orderId);
        if (order.getStatus() != LabOrderStatus.SAMPLE_COLLECTED &&
            order.getStatus() != LabOrderStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Results can only be entered after sample collection");
        }
        LabTestResult test = order.getTests().stream()
            .filter(t -> t.getId().equals(testId)).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found in this order"));
        if (test.getStatus() == LabTestStatus.RESULTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A result is already recorded; corrections require an audit workflow");
        }

        test.setResultValue(request.resultValue().trim());
        test.setUnit(request.unit());
        test.setReferenceRange(request.referenceRange());
        test.setAbnormalFlag(request.abnormalFlag());
        test.setResultNotes(request.resultNotes());
        test.setStatus(LabTestStatus.RESULTED);
        test.setResultedAt(Instant.now());
        order.setStatus(LabOrderStatus.IN_PROGRESS);

        boolean allResulted = order.getTests().stream().allMatch(t -> t.getStatus() == LabTestStatus.RESULTED);
        if (allResulted) {
            order.setStatus(LabOrderStatus.COMPLETED);
            order.setCompletedAt(Instant.now());
        }
        return toResponse(labOrderRepository.save(order));
    }

    @Transactional
    public LabOrderResponse review(UUID orderId, LabReviewRequest request, String username) {
        LabOrder order = labOrderRepository.findByIdAndDoctor_User_Username(orderId, username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lab order not found"));
        if (order.getStatus() != LabOrderStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only completed lab orders can be reviewed");
        }
        order.setReviewedAt(Instant.now());
        order.setReviewNotes(request.reviewNotes());
        return toResponse(labOrderRepository.save(order));
    }

    private LabOrder getOrder(UUID id) {
        return labOrderRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lab order not found"));
    }

    private LabOrderResponse toResponse(LabOrder order) {
        Doctor doctor = order.getDoctor();
        List<LabOrderResponse.LabTestResponse> tests = order.getTests().stream()
            .map(t -> new LabOrderResponse.LabTestResponse(
                t.getId(), t.getTestName(), t.getSpecimen(), t.getStatus(),
                t.getResultValue(), t.getUnit(), t.getReferenceRange(),
                t.getAbnormalFlag(), t.getResultNotes(), t.getResultedAt()))
            .toList();
        return new LabOrderResponse(
            order.getId(), order.getPatient().getId(), order.getEncounter().getId(),
            doctor.getFirstName() + " " + doctor.getLastName(), order.getStatus(),
            order.getClinicalIndication(), order.getOrderedAt(), order.getSampleCollectedAt(),
            order.getCompletedAt(), order.getReviewedAt(), order.getReviewNotes(), tests);
    }
}
