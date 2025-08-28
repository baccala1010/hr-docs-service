package com.example.hrds.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "number_sequences")
@Data
@EqualsAndHashCode(callSuper = true)
public class NumberSequence extends BaseEntity {

    @Column(name = "doc_type", unique = true, nullable = false)
    private String docType;

    @Column(nullable = false)
    private String pattern;

    @Column(name = "last_value")
    private Integer lastValue = 0;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
}
