package com.example.hrds.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "approvals")
@Data
@EqualsAndHashCode(callSuper = true)
public class Approval extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(name = "step_index", nullable = false)
    private Integer stepIndex;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id", nullable = false)
    private User approver;

    @Enumerated(EnumType.STRING)
    private ApprovalStatus status = ApprovalStatus.PENDING;

    private String comment;

    @Column(name = "acted_at")
    private LocalDateTime actedAt;

    public enum ApprovalStatus {
        PENDING, APPROVED, REJECTED
    }
}
