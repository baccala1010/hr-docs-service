package com.example.hrds.repository;

import com.example.hrds.domain.entity.ResignationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResignationRequestRepository extends JpaRepository<ResignationRequest, UUID> {

    List<ResignationRequest> findByEmployeeId(UUID employeeId);

    List<ResignationRequest> findByStatus(ResignationRequest.ResignationStatus status);
}
