package com.hospital.audit.service;

import com.hospital.audit.dto.AuditLogResponse;
import com.hospital.audit.entity.AuditLog;
import com.hospital.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditLogService {
    private final AuditLogRepository repository;

    @Transactional
    public void record(AuditLog log) {
        repository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> findAll(Pageable pageable) {
        return repository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> findByActor(String actor, Pageable pageable) {
        return repository.findByActorUsernameContainingIgnoreCaseOrderByCreatedAtDesc(
            actor, pageable).map(this::toResponse);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogResponse(log.getId(), log.getActorUsername(),
            log.getAction(), log.getResource(), log.getResourcePath(),
            log.getHttpMethod(), log.getHttpStatus(), log.getIpAddress(),
            log.getUserAgent(), log.getDurationMs(), log.getCreatedAt());
    }
}
