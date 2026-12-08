package com.hospital.clinical.file.service;

import com.hospital.clinical.file.dto.MedicalFileResponse;
import com.hospital.clinical.file.entity.MedicalFile;
import com.hospital.clinical.file.enums.MedicalFileCategory;
import com.hospital.clinical.file.repository.MedicalFileRepository;
import com.hospital.doctor.entity.Doctor;
import com.hospital.encounter.entity.Encounter;
import com.hospital.encounter.repository.EncounterRepository;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MedicalFileService {
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final java.util.Set<String> ALLOWED_TYPES =
        java.util.Set.of("application/pdf", "image/jpeg", "image/png", "text/plain");

    private final MedicalFileRepository fileRepository;
    private final PatientRepository patientRepository;
    private final EncounterRepository encounterRepository;
    private final MinioStorageService storage;

    @Transactional
    public MedicalFileResponse uploadForSelf(
            MultipartFile file, MedicalFileCategory category, String description, String username) {
        Patient patient = patientRepository.findByUser_Username(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient profile not found"));
        return store(file, category, description, patient, patient.getUser(), null);
    }

    @Transactional
    public MedicalFileResponse uploadForEncounter(
            UUID encounterId, MultipartFile file, MedicalFileCategory category,
            String description, String username) {
        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter not found"));
        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only upload files for your own encounters");
        }
        if (!encounter.getDoctor().isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Inactive doctors cannot upload clinical files");
        }
        return store(file, category, description, encounter.getPatient(),
            encounter.getDoctor().getUser(), encounter);
    }

    @Transactional(readOnly = true)
    public List<MedicalFileResponse> getMine(String username) {
        return fileRepository.findAllByPatient_User_UsernameOrderByUploadedAtDesc(username)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<MedicalFileResponse> getForEncounter(UUID encounterId, String username) {
        Encounter encounter = encounterRepository.findById(encounterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encounter not found"));
        if (!encounter.getDoctor().getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view files for your own encounters");
        }
        return fileRepository.findAllByEncounter_IdOrderByUploadedAtDesc(encounterId)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DownloadedFile download(UUID fileId, String username) {
        MedicalFile file = fileRepository.findById(fileId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found"));

        boolean patientOwner = file.getPatient().getUser().getUsername().equals(username);
        boolean treatingDoctor = file.getEncounter() != null &&
            file.getEncounter().getDoctor().getUser().getUsername().equals(username);
        if (!patientOwner && !treatingDoctor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to access this file");
        }

        try {
            return new DownloadedFile(file.getOriginalFileName(), file.getContentType(),
                storage.get(file.getObjectKey()));
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to retrieve medical file");
        }
    }

    private MedicalFileResponse store(
            MultipartFile file, MedicalFileCategory category, String description,
            Patient patient, User uploader, Encounter encounter) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A non-empty file is required");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Maximum file size is 10 MB");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Only PDF, JPEG, PNG and plain-text files are accepted");
        }
        if (category == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File category is required");
        }

        String originalName = file.getOriginalFilename() == null ? "document" :
            java.nio.file.Paths.get(file.getOriginalFilename()).getFileName().toString();
        String objectKey = UUID.randomUUID().toString();

        try {
            byte[] bytes = file.getBytes();
            storage.put(objectKey, bytes, contentType);

            MedicalFile entity = new MedicalFile();
            entity.setPatient(patient);
            entity.setEncounter(encounter);
            entity.setUploadedBy(uploader);
            entity.setObjectKey(objectKey);
            entity.setOriginalFileName(originalName);
            entity.setContentType(contentType);
            entity.setFileSize(bytes.length);
            entity.setCategory(category);
            entity.setDescription(description);
            try {
                return toResponse(fileRepository.save(entity));
            } catch (RuntimeException dbError) {
                storage.deleteQuietly(objectKey);
                throw dbError;
            }
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to store medical file");
        }
    }

    private MedicalFileResponse toResponse(MedicalFile file) {
        return new MedicalFileResponse(
            file.getId(), file.getPatient().getId(),
            file.getEncounter() == null ? null : file.getEncounter().getId(),
            file.getOriginalFileName(), file.getContentType(), file.getFileSize(),
            file.getCategory(), file.getDescription(), file.getUploadedBy().getUsername(),
            file.getUploadedAt());
    }

    public record DownloadedFile(String fileName, String contentType, byte[] bytes) {}
}
