package com.example.hrds.repository;

import com.example.hrds.domain.entity.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID>, JpaSpecificationExecutor<Document> {

    @Query("SELECT d FROM Document d WHERE " +
           "(:type IS NULL OR d.type = :type) AND " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:employeeId IS NULL OR d.employee.id = :employeeId) AND " +
           "(:from IS NULL OR d.date >= :from) AND " +
           "(:to IS NULL OR d.date <= :to)")
    Page<Document> findByFilters(@Param("type") Document.DocumentType type,
                                @Param("status") Document.DocumentStatus status,
                                @Param("employeeId") UUID employeeId,
                                @Param("from") LocalDate from,
                                @Param("to") LocalDate to,
                                Pageable pageable);

    List<Document> findByEmployeeId(UUID employeeId);

    @Query("SELECT d FROM Document d JOIN FETCH d.employee WHERE d.id = :id")
    Document findByIdWithEmployee(@Param("id") UUID id);
}
