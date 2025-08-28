package com.example.hrds.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "contracts")
@Data
@EqualsAndHashCode(callSuper = true)
public class Contract extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    
    @Column(unique = true)
    private String number;
    
    @Column(name = "signed_at")
    private LocalDate signedAt;
    
    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;
    
    @Column(name = "effective_to")
    private LocalDate effectiveTo;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal salary;
    
    @Enumerated(EnumType.STRING)
    private ContractType type = ContractType.LABOR;
    
    @Enumerated(EnumType.STRING)
    private ContractStatus status = ContractStatus.DRAFT;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id")
    private FileStorage file;

    public enum ContractType {
        LABOR, NDA
    }

    public enum ContractStatus {
        DRAFT, ACTIVE, TERMINATED
    }
}
