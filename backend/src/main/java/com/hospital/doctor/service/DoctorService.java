
package com.hospital.doctor.service;

import com.hospital.department.entity.Department;
import com.hospital.department.repository.DepartmentRepository;
import com.hospital.doctor.dto.*;
import com.hospital.doctor.entity.Doctor;
import com.hospital.doctor.repository.DoctorRepository;
import com.hospital.user.entity.User;
import com.hospital.user.enums.Role;
import com.hospital.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(
        DoctorRepository doctorRepository,
        DepartmentRepository departmentRepository,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public DoctorResponse create(DoctorCreateRequest request) {

        String username = request.username().trim().toLowerCase();
        String email = request.email().trim().toLowerCase();
        String license = request.licenseNumber().trim().toUpperCase();

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Username already exists"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Email already exists"
            );
        }

        if (doctorRepository.existsByLicenseNumberIgnoreCase(license)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Medical license already exists"
            );
        }

        Department department = departmentRepository
            .findById(request.departmentId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Department not found"
            ));

        if (!department.isActive()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot assign a doctor to an inactive department"
            );
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(
            passwordEncoder.encode(request.temporaryPassword())
        );
        user.setRole(Role.DOCTOR);
        user.setEnabled(true);

        user = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setDepartment(department);
        doctor.setFirstName(request.firstName().trim());
        doctor.setLastName(request.lastName().trim());
        doctor.setLicenseNumber(license);
        doctor.setSpecialization(request.specialization().trim());
        doctor.setYearsOfExperience(request.yearsOfExperience());
        doctor.setQualification(request.qualification());
        doctor.setConsultationFee(request.consultationFee());

        return toResponse(doctorRepository.save(doctor));
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> getAll() {
        return doctorRepository.findAllByActiveTrueOrderByUser_UsernameAsc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse getById(UUID id) {
        return toResponse(findDoctor(id));
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> getByDepartment(UUID departmentId) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Department not found"
            );
        }

        return doctorRepository
            .findAllByDepartment_IdAndActiveTrue(departmentId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> searchBySpecialization(String specialization) {
        if (specialization == null || specialization.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Specialization is required"
            );
        }

        return doctorRepository
            .findAllBySpecializationContainingIgnoreCaseAndActiveTrue(
                specialization.trim()
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public DoctorResponse update(
        UUID id,
        DoctorUpdateRequest request
    ) {
        Doctor doctor = findDoctor(id);

        Department department = departmentRepository
            .findById(request.departmentId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Department not found"
            ));

        if (!department.isActive()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot assign a doctor to an inactive department"
            );
        }

        doctor.setFirstName(request.firstName().trim());
        doctor.setLastName(request.lastName().trim());
        doctor.setDepartment(department);
        doctor.setSpecialization(request.specialization().trim());
        doctor.setYearsOfExperience(request.yearsOfExperience());
        doctor.setQualification(request.qualification());
        doctor.setConsultationFee(request.consultationFee());

        if (request.active() != null) {
            doctor.setActive(request.active());
        }

        return toResponse(doctorRepository.save(doctor));
    }

    private Doctor findDoctor(UUID id) {
        return doctorRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Doctor not found"
            ));
    }

    private DoctorResponse toResponse(Doctor doctor) {
        User user = doctor.getUser();
        Department department = doctor.getDepartment();

        return new DoctorResponse(
            doctor.getId(),
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            doctor.getFirstName(),
            doctor.getLastName(),
            department.getId(),
            department.getName(),
            doctor.getLicenseNumber(),
            doctor.getSpecialization(),
            doctor.getYearsOfExperience(),
            doctor.getQualification(),
            doctor.getConsultationFee(),
            doctor.isActive(),
            doctor.getCreatedAt(),
            doctor.getUpdatedAt()
        );
    }
}
