package com.ebookstore.repository;

import com.ebookstore.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, String> {
    
    Optional<CartItem> findByCartIdAndProductId(String cartId, String productId);
}

// Made with Bob
