package com.example.hrds.repository;

import com.example.hrds.domain.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByEmployeeId(UUID employeeId);

    Optional<Order> findByNumber(String number);

    boolean existsByNumber(String number);

    List<Order> findByStatus(Order.OrderStatus status);
}
