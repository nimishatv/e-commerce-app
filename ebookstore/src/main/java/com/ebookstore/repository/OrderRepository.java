package com.ebookstore.repository;

import com.ebookstore.model.Order;
import com.ebookstore.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    
    Page<Order> findByUserId(String userId, Pageable pageable);
    
    Page<Order> findByUserIdAndStatus(String userId, OrderStatus status, Pageable pageable);
    
    Optional<Order> findByOrderNumber(String orderNumber);
}

// Made with Bob
