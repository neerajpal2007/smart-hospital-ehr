
package com.hospital.appointment.repository;

import com.hospital.appointment.entity.Appointment;
import com.hospital.appointment.enums.AppointmentStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository
    extends JpaRepository<Appointment, UUID> {

    @Query("""
        SELECT COUNT(a) > 0
        FROM Appointment a
        WHERE a.doctor.id = :doctorId
          AND a.status <> :cancelled
          AND a.startAt < :requestedEnd
          AND a.endAt > :requestedStart
    """)
    boolean hasDoctorConflict(
        @Param("doctorId") UUID doctorId,
        @Param("requestedStart") Instant requestedStart,
        @Param("requestedEnd") Instant requestedEnd,
        @Param("cancelled") AppointmentStatus cancelled
    );

    @Query("""
        SELECT COUNT(a) > 0
        FROM Appointment a
        WHERE a.patient.id = :patientId
          AND a.status <> :cancelled
          AND a.startAt < :requestedEnd
          AND a.endAt > :requestedStart
    """)
    boolean hasPatientConflict(
        @Param("patientId") UUID patientId,
        @Param("requestedStart") Instant requestedStart,
        @Param("requestedEnd") Instant requestedEnd,
        @Param("cancelled") AppointmentStatus cancelled
    );

    List<Appointment> findAllByPatient_IdOrderByStartAtDesc(UUID patientId);

    List<Appointment> findAllByDoctor_IdOrderByStartAtAsc(UUID doctorId);

    List<Appointment> findAllByDoctor_IdAndStartAtBetweenOrderByStartAtAsc(
        UUID doctorId,
        Instant from,
        Instant to
    );
}
