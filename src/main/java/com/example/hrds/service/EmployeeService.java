package com.example.hrds.service;

import com.example.hrds.domain.entity.Employee;
import com.example.hrds.dto.request.CreateEmployeeRequest;
import com.example.hrds.repository.EmployeeRepository;
import com.example.hrds.repository.DepartmentRepository;
import com.example.hrds.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final AuditService auditService;

    public Employee createEmployee(CreateEmployeeRequest request) {
        Employee employee = new Employee();
        employee.setFullName(request.getFullName());
        employee.setIin(request.getIin());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setBirthDate(request.getBirthDate());
        employee.setEmployedAt(request.getEmployedAt());
        employee.setSalaryBase(request.getSalaryBase());
        employee.setSalaryCurrency(request.getSalaryCurrency());
        employee.setWorkSchedule(request.getWorkSchedule());
        employee.setGrade(request.getGrade());

        if (request.getEmploymentType() != null) {
            employee.setEmploymentType(Employee.EmploymentType.valueOf(request.getEmploymentType()));
        }

        if (request.getDepartmentId() != null) {
            employee.setDepartment(departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found")));
        }

        if (request.getPositionId() != null) {
            employee.setPosition(positionRepository.findById(request.getPositionId())
                .orElseThrow(() -> new RuntimeException("Position not found")));
        }

        if (request.getManagerId() != null) {
            employee.setManager(employeeRepository.findById(request.getManagerId())
                .orElseThrow(() -> new RuntimeException("Manager not found")));
        }

        Employee savedEmployee = employeeRepository.save(employee);
        auditService.logAction("CREATE", "Employee", savedEmployee.getId(), null);

        return savedEmployee;
    }

    @Transactional(readOnly = true)
    public Page<Employee> findEmployees(String query, UUID departmentId,
                                      Employee.EmployeeStatus status, Pageable pageable) {
        return employeeRepository.findByFilters(query, departmentId, status, pageable);
    }

    @Transactional(readOnly = true)
    public Employee findById(UUID id) {
        return employeeRepository.findByIdWithDetails(id)
            .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public Employee updateEmployee(UUID id, CreateEmployeeRequest request) {
        Employee employee = findById(id);

        employee.setFullName(request.getFullName());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setSalaryBase(request.getSalaryBase());
        employee.setWorkSchedule(request.getWorkSchedule());
        employee.setGrade(request.getGrade());

        Employee savedEmployee = employeeRepository.save(employee);
        auditService.logAction("UPDATE", "Employee", savedEmployee.getId(), null);

        return savedEmployee;
    }

    public void deactivateEmployee(UUID id) {
        Employee employee = findById(id);
        employee.setStatus(Employee.EmployeeStatus.TERMINATED);
        employeeRepository.save(employee);
        auditService.logAction("DEACTIVATE", "Employee", employee.getId(), null);
    }
}
