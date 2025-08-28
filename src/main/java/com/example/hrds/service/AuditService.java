package com.example.hrds.service;

import com.example.hrds.domain.entity.AuditLog;
import com.example.hrds.domain.entity.User;
import com.example.hrds.repository.AuditLogRepository;
import com.example.hrds.repository.UserRepository;
import com.example.hrds.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public void logAction(String action, String entity, UUID entityId, Map<String, Object> dataDiff) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setAction(action);
            auditLog.setEntity(entity);
            auditLog.setEntityId(entityId);
            auditLog.setDataDiff(dataDiff);
            auditLog.setTimestamp(LocalDateTime.now());

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof UserPrincipal userPrincipal) {
                User user = userRepository.findById(userPrincipal.getId()).orElse(null);
                auditLog.setUser(user);
            }

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("Failed to log audit action: " + e.getMessage());
        }
    }
}
