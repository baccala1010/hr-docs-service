package com.example.hrds.service;

import com.example.hrds.domain.entity.Position;
import com.example.hrds.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PositionService {

    private final PositionRepository positionRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<Position> findAll() {
        return positionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Position findById(UUID id) {
        return positionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Position not found"));
    }

    public Position create(Position position) {
        Position saved = positionRepository.save(position);
        auditService.logAction("CREATE", "Position", saved.getId(), null);
        return saved;
    }

    public Position update(UUID id, Position position) {
        Position existing = findById(id);
        existing.setName(position.getName());
        existing.setCode(position.getCode());

        Position saved = positionRepository.save(existing);
        auditService.logAction("UPDATE", "Position", saved.getId(), null);
        return saved;
    }

    public void delete(UUID id) {
        Position position = findById(id);
        positionRepository.delete(position);
        auditService.logAction("DELETE", "Position", id, null);
    }
}
