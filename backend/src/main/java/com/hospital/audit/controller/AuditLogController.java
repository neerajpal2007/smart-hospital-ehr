package com.hospital.audit.controller;

import com.hospital.audit.dto.AuditLogResponse;
import com.hospital.audit.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {
    private final AuditLogService service;

    @GetMapping
    public Page<AuditLogResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");
        }
        return service.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @GetMapping("/actor")
    public Page<AuditLogResponse> getByActor(
            @RequestParam String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        if (username.isBlank() || page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Provide username, page >= 0 and size between 1 and 100");
        }
        return service.findByActor(username, PageRequest.of(page, size,
            Sort.by(Sort.Direction.DESC, "createdAt"))));
    }
}
