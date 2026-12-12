package com.pms.backend.repository;

import com.pms.backend.entity.AuditLog;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AuditLogRepositoryTest {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void saveAndFindByIdTest() {

        AuditLog auditLog = new AuditLog();

        AuditLog saved = auditLogRepository.save(auditLog);

        assertNotNull(saved.getId());

        assertTrue(auditLogRepository
                .findById(saved.getId())
                .isPresent());
    }
}