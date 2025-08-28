package com.example.hrds.repository;

import com.example.hrds.domain.entity.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContractRepository extends JpaRepository<Contract, UUID> {

    List<Contract> findByEmployeeId(UUID employeeId);

    @Query("SELECT c FROM Contract c WHERE c.employee.id = :employeeId AND c.status = 'ACTIVE'")
    Optional<Contract> findActiveByEmployeeId(@Param("employeeId") UUID employeeId);

    Optional<Contract> findByNumber(String number);

    boolean existsByNumber(String number);
}
