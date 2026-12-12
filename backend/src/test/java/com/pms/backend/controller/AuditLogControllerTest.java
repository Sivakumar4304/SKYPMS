package com.pms.backend.controller;

import com.pms.backend.dto.response.AuditLogResponse;
import com.pms.backend.service.AuditLogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditLogControllerTest {

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private AuditLogController controller;

    @Test
    void getAllAuditLogsTest() {
        Page<AuditLogResponse> page =
                new PageImpl<>(List.of(mock(AuditLogResponse.class)));

        when(auditLogService.getAllAuditLogs(0, 10)).thenReturn(page);

        Page<AuditLogResponse> result = controller.getAllAuditLogs(0, 10);

        assertEquals(page, result);
        verify(auditLogService).getAllAuditLogs(0, 10);
    }
}