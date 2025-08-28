package com.example.hrds.service;

import com.example.hrds.domain.entity.Employee;
import com.example.hrds.domain.entity.Department;
import com.example.hrds.domain.entity.Position;
import com.example.hrds.repository.EmployeeRepository;
import com.example.hrds.repository.DepartmentRepository;
import com.example.hrds.repository.PositionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class EmployeeServiceIntegrationTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private PositionRepository positionRepository;

    private Department testDepartment;
    private Position testPosition;

    @BeforeEach
    void setUp() {
        testDepartment = new Department();
        testDepartment.setName("IT Department");
        testDepartment.setCode("IT");
        testDepartment = departmentRepository.save(testDepartment);

        testPosition = new Position();
        testPosition.setName("Software Developer");
        testPosition.setCode("DEV");
        testPosition = positionRepository.save(testPosition);
    }

    @Test
    void shouldCreateAndRetrieveEmployee() {
        Employee employee = new Employee();
        employee.setFullName("Test Employee");
        employee.setIin("123456789012");
        employee.setEmail("test@company.com");
        employee.setEmployedAt(LocalDate.now());
        employee.setDepartment(testDepartment);
        employee.setPosition(testPosition);
        employee.setSalaryBase(new BigDecimal("500000"));
        employee.setSalaryCurrency("KZT");

        Employee saved = employeeRepository.save(employee);
        Employee retrieved = employeeRepository.findById(saved.getId()).orElse(null);

        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getFullName()).isEqualTo("Test Employee");
        assertThat(retrieved.getDepartment().getName()).isEqualTo("IT Department");
        assertThat(retrieved.getPosition().getName()).isEqualTo("Software Developer");
    }

    @Test
    void shouldFindEmployeesByDepartment() {
        Employee employee1 = createEmployee("Employee 1", testDepartment);
        Employee employee2 = createEmployee("Employee 2", testDepartment);
        employeeRepository.save(employee1);
        employeeRepository.save(employee2);

        var employees = employeeRepository.findByDepartmentId(testDepartment.getId());

        assertThat(employees).hasSize(2);
    }

    private Employee createEmployee(String name, Department department) {
        Employee employee = new Employee();
        employee.setFullName(name);
        employee.setEmployedAt(LocalDate.now());
        employee.setDepartment(department);
        employee.setPosition(testPosition);
        return employee;
    }
}
