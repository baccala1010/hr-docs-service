package com.example.hrds.service;

import com.example.hrds.domain.entity.Department;
import com.example.hrds.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Department findById(UUID id) {
        return departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    public Department create(Department department) {
        Department saved = departmentRepository.save(department);
        auditService.logAction("CREATE", "Department", saved.getId(), null);
        return saved;
    }

    public Department update(UUID id, Department department) {
        Department existing = findById(id);
        existing.setName(department.getName());
        existing.setCode(department.getCode());
        existing.setParent(department.getParent());

        Department saved = departmentRepository.save(existing);
        auditService.logAction("UPDATE", "Department", saved.getId(), null);
        return saved;
    }

    public void delete(UUID id) {
        Department department = findById(id);
        departmentRepository.delete(department);
        auditService.logAction("DELETE", "Department", id, null);
    }
}
