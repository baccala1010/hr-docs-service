package com.example.hrds.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "employees")
@Data
@EqualsAndHashCode(callSuper = true)
public class Employee extends BaseEntity {

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(unique = true)
    private String iin;

    private String email;

    private String phone;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "employed_at", nullable = false)
    private LocalDate employedAt;

    @Column(name = "terminated_at")
    private LocalDate terminatedAt;

    @Enumerated(EnumType.STRING)
    private EmployeeStatus status = EmployeeStatus.ACTIVE;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne
    @JoinColumn(name = "position_id")
    private Position position;

    private String grade;

    @Column(name = "employment_type")
    @Enumerated(EnumType.STRING)
    private EmploymentType employmentType = EmploymentType.FULL;

    @Column(name = "salary_base", precision = 15, scale = 2)
    private BigDecimal salaryBase;

    @Column(name = "salary_currency")
    private String salaryCurrency = "KZT";

    @Column(name = "work_schedule")
    private String workSchedule;

    @ManyToOne
    @JoinColumn(name = "manager_id")
    private Employee manager;

    @OneToMany(mappedBy = "manager")
    private List<Employee> subordinates;

    @OneToMany(mappedBy = "employee")
    private List<Contract> contracts;

    @OneToMany(mappedBy = "employee")
    private List<Order> orders;

    @OneToMany(mappedBy = "employee")
    private List<Document> documents;

    public enum EmployeeStatus {
        ACTIVE, ON_LEAVE, TERMINATED
    }

    public enum EmploymentType {
        FULL, PART
    }
}
