package com.ebookstore.repository;

import com.ebookstore.model.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrandRepository extends JpaRepository<Brand, String> {
    
    Optional<Brand> findByName(String name);
    
    @Query("SELECT DISTINCT b FROM Brand b JOIN b.products p WHERE p.category.id = :categoryId")
    List<Brand> findByCategoryId(@Param("categoryId") String categoryId);
}

// Made with Bob
