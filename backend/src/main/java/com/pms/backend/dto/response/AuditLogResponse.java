
package com.pms.backend.dto.response;

import com.pms.backend.enums.AuditAction;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AuditLogResponse {

    private Long id;
    private Long userId;
    private String userRole;
    private AuditAction action;
    private String description;
    private LocalDateTime createdAt;
}
