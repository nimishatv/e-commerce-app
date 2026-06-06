package com.ebookstore.controller;

import com.ebookstore.dto.response.PageResponse;
import com.ebookstore.dto.response.ProductResponse;
import com.ebookstore.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product catalog endpoints")
public class ProductController {
    
    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Search products", description = "Search and filter products with pagination")
    public ResponseEntity<PageResponse<ProductResponse>> searchProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Page<ProductResponse> products = productService.searchProducts(
                query, categoryId, brandId, minPrice, maxPrice, pageable);
        
        return ResponseEntity.ok(new PageResponse<>(products));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieve detailed product information")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable String id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/{id}/related")
    @Operation(summary = "Get related products", description = "Get products related to the specified product")
    public ResponseEntity<List<ProductResponse>> getRelatedProducts(
            @PathVariable String id,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(productService.getRelatedProducts(id, limit));
    }
}

// Made with Bob
