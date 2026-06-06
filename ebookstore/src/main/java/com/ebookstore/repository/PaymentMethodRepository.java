package com.ebookstore.repository;

import com.ebookstore.model.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, String> {
    
    List<PaymentMethod> findByUserId(String userId);
    
    Optional<PaymentMethod> findByUserIdAndIsDefaultTrue(String userId);
}

// Made with Bob
