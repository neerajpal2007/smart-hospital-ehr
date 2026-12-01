package com.hospital.clinical.observation.service;

import com.hospital.clinical.observation.dto.*;
import com.hospital.clinical.observation.entity.Observation;
import com.hospital.clinical.observation.enums.*;
import com.hospital.clinical.observation.repository.ObservationRepository;
import com.hospital.encounter.entity.Encounter;
import com.hospital.encounter.enums.EncounterStatus;
import com.hospital.encounter.repository.EncounterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ObservationService {

    private final ObservationRepository observationRepository;
    private final EncounterRepository encounterRepository;

    private static final Map<ObservationType, String> EXPECTED_UNITS =
        Map.of(
            ObservationType.HEART_RATE, "bpm",
            ObservationType.SYSTOLIC_BLOOD_PRESSURE, "mmHg",
            ObservationType.DIASTOLIC_BLOOD_PRESSURE, "mmHg",
            ObservationType.BODY_TEMPERATURE, "Cel",
            ObservationType.OXYGEN_SATURATION, "%",
            ObservationType.RESPIRATORY_RATE, "/min",
            ObservationType.HEIGHT, "cm",
            ObservationType.WEIGHT, "kg",
            ObservationType.BMI, "kg/m2",
            ObservationType.BLOOD_GLUCOSE, "mg/dL"
        );

    @Transactional
    public ObservationResponse create(
            UUID encounterId,
            ObservationCreateRequest request,
            String username) {

        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Encounter not found"
            ));

        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You can only record observations for your own encounters"
            );
        }

        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Observations can only be added to an in-progress encounter"
            );
        }

        String expectedUnit = EXPECTED_UNITS.get(request.type());

        if (expectedUnit == null ||
                !expectedUnit.equals(request.unit().trim())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid unit for observation type. Expected: " + expectedUnit
            );
        }

        if (request.type() == ObservationType.BMI) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "BMI is calculated automatically from height and weight"
            );
        }

        Instant measuredAt = request.measuredAt() != null
            ? request.measuredAt()
            : Instant.now();

        if (measuredAt.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Measurement time cannot be in the future"
            );
        }

        Observation observation = Observation.builder()
            .encounter(encounter)
            .type(request.type())
            .value(request.value())
            .unit(expectedUnit)
            .source(ObservationSource.MEASURED)
            .notes(request.notes())
            .measuredAt(measuredAt)
            .build();

        Observation saved = observationRepository.save(observation);

        if (request.type() == ObservationType.HEIGHT ||
                request.type() == ObservationType.WEIGHT) {
            calculateAndSaveBmi(encounter, measuredAt);
        }

        return toResponse(saved);
    }

    private void calculateAndSaveBmi(
            Encounter encounter,
            Instant measuredAt) {

        var height = observationRepository
            .findFirstByEncounter_IdAndTypeAndSourceOrderByMeasuredAtDesc(
                encounter.getId(),
                ObservationType.HEIGHT,
                ObservationSource.MEASURED
            );

        var weight = observationRepository
            .findFirstByEncounter_IdAndTypeAndSourceOrderByMeasuredAtDesc(
                encounter.getId(),
                ObservationType.WEIGHT,
                ObservationSource.MEASURED
            );

        if (height.isEmpty() || weight.isEmpty()) {
            return;
        }

        BigDecimal heightInMeters = height.get().getValue()
            .divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP);

        BigDecimal heightSquared = heightInMeters.multiply(heightInMeters);

        if (heightSquared.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        BigDecimal bmi = weight.get().getValue()
            .divide(heightSquared, 2, RoundingMode.HALF_UP);

        // Keep a BMI record for each recalculation so the history
        // of derived measurements is preserved.
        Observation derived = Observation.builder()
            .encounter(encounter)
            .type(ObservationType.BMI)
            .value(bmi)
            .unit("kg/m2")
            .source(ObservationSource.DERIVED)
            .notes("Automatically calculated from recorded height and weight")
            .measuredAt(measuredAt)
            .build();

        observationRepository.save(derived);
    }

    @Transactional(readOnly = true)
    public List<ObservationResponse> getByEncounter(UUID encounterId) {

        if (!encounterRepository.existsById(encounterId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Encounter not found"
            );
        }

        return observationRepository
            .findAllByEncounter_IdOrderByMeasuredAtDesc(encounterId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ObservationResponse> getMyObservations(String username) {

        return observationRepository
            .findAllByEncounter_Patient_User_UsernameOrderByMeasuredAtDesc(
                username
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private ObservationResponse toResponse(Observation o) {
        return new ObservationResponse(
            o.getId(),
            o.getEncounter().getId(),
            o.getType(),
            o.getValue(),
            o.getUnit(),
            o.getSource(),
            o.getNotes(),
            o.getMeasuredAt()
        );
    }
}