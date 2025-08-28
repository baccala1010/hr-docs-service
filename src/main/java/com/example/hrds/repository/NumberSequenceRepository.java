package com.example.hrds.repository;

import com.example.hrds.domain.entity.NumberSequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NumberSequenceRepository extends JpaRepository<NumberSequence, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ns FROM NumberSequence ns WHERE ns.docType = :docType")
    Optional<NumberSequence> findByDocTypeForUpdate(@Param("docType") String docType);

    Optional<NumberSequence> findByDocType(String docType);
}
