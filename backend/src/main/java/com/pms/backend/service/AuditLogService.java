
package com.pms.backend.service;

import com.pms.backend.entity.AuditLog;
import com.pms.backend.entity.User;
import com.pms.backend.enums.AuditAction;
import com.pms.backend.dto.response.AuditLogResponse;
import com.pms.backend.repository.AuditLogRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    // Save audit log
    public void log(AuditAction action, String description) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !(authentication.getPrincipal() instanceof User)) {
            throw new IllegalStateException(
                    "Unable to identify authenticated user for audit log"
            );
        }

        User user = (User) authentication.getPrincipal();

        String role = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .findFirst()
                .orElse("UNKNOWN");

        AuditLog auditLog = AuditLog.builder()
                .userId(user.getId())
                .userRole(role)
                .action(action)
                .description(description)
                .build();

        auditLogRepository.save(auditLog);
    }

    // Get all audit logs with pagination
    public Page<AuditLogResponse> getAllAuditLogs(int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return auditLogRepository.findAll(pageable)
                .map(auditLog -> AuditLogResponse.builder()
                        .id(auditLog.getId())
                        .userId(auditLog.getUserId())
                        .userRole(auditLog.getUserRole())
                        .action(auditLog.getAction())
                        .description(auditLog.getDescription())
                        .createdAt(auditLog.getCreatedAt())
                        .build()
                );
    }
}
