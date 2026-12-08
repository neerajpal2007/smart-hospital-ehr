package com.hospital.clinical.file.controller;

import com.hospital.clinical.file.dto.MedicalFileResponse;
import com.hospital.clinical.file.enums.MedicalFileCategory;
import com.hospital.clinical.file.service.MedicalFileService;
import com.hospital.clinical.file.service.MedicalFileService.DownloadedFile;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/medical-files")
@RequiredArgsConstructor
public class MedicalFileController {
    private final MedicalFileService medicalFileService;

    @PostMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('PATIENT')")
    public MedicalFileResponse uploadForSelf(
            @RequestPart("file") MultipartFile file,
            @RequestParam MedicalFileCategory category,
            @RequestParam(required = false) String description,
            Authentication authentication) {
        return medicalFileService.uploadForSelf(file, category, description, authentication.getName());
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<MedicalFileResponse> getMine(Authentication authentication) {
        return medicalFileService.getMine(authentication.getName());
    }

    @PostMapping(value = "/encounters/{encounterId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DOCTOR')")
    public MedicalFileResponse uploadForEncounter(
            @PathVariable UUID encounterId,
            @RequestPart("file") MultipartFile file,
            @RequestParam MedicalFileCategory category,
            @RequestParam(required = false) String description,
            Authentication authentication) {
        return medicalFileService.uploadForEncounter(
            encounterId, file, category, description, authentication.getName());
    }

    @GetMapping("/encounters/{encounterId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<MedicalFileResponse> getForEncounter(
            @PathVariable UUID encounterId, Authentication authentication) {
        return medicalFileService.getForEncounter(encounterId, authentication.getName());
    }

    @GetMapping("/{fileId}/download")
    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR')")
    public ResponseEntity<ByteArrayResource> download(
            @PathVariable UUID fileId, Authentication authentication) {
        DownloadedFile file = medicalFileService.download(fileId, authentication.getName());
        String safeName = file.fileName().replace("\r", "_").replace("\n", "_").replace("\"", "_");

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(file.contentType()))
            .contentLength(file.bytes().length)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(safeName).build().toString())
            .header("X-Content-Type-Options", "nosniff")
            .body(new ByteArrayResource(file.bytes()));
    }
}
