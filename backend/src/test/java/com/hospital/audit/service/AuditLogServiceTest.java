package com.hospital.audit.service;

import com.hospital.audit.entity.AuditLog;
import com.hospital.audit.repository.AuditLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {
    @Mock AuditLogRepository repository;
    @InjectMocks AuditLogService service;

    @Test
    void recordPersistsAuditEntry() {
        AuditLog log = new AuditLog(
            "admin", "READ", "PATIENT", "/api/v1/patients",
            "GET", 200, "127.0.0.1", "JUnit", 12L
        );

        service.record(log);

        verify(repository).save(log);
    }
}
