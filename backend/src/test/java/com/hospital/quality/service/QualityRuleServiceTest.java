package com.hospital.quality.service;

import com.hospital.quality.dto.QualityRuleRequest;
import com.hospital.quality.enums.QualityRuleCategory;
import com.hospital.quality.enums.QualityRuleSeverity;
import com.hospital.quality.repository.QualityRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QualityRuleServiceTest {
    @Mock QualityRuleRepository repository;
    @InjectMocks QualityRuleService service;

    @Test
    void createRejectsUnknownRuleCode() {
        var exception = assertThrows(
            ResponseStatusException.class,
            () -> service.create("CUSTOM_SQL", request("PATIENT"))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void createRejectsRuleConfiguredForWrongResource() {
        var exception = assertThrows(
            ResponseStatusException.class,
            () -> service.create("PATIENT_DOB_MISSING", request("DIAGNOSIS"))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void createRejectsDuplicateRuleCode() {
        when(repository.existsByRuleCode("PATIENT_DOB_MISSING")).thenReturn(true);

        var exception = assertThrows(
            ResponseStatusException.class,
            () -> service.create(" patient_dob_missing ", request("PATIENT"))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(any());
    }

    private QualityRuleRequest request(String resourceType) {
        return new QualityRuleRequest(
            "Missing date of birth", "Check patient DOB",
            QualityRuleCategory.COMPLETENESS, QualityRuleSeverity.MEDIUM,
            resourceType, true
        );
    }
}
