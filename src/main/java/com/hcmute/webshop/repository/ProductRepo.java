package com.hcmute.webshop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcmute.webshop.domain.ProductEntity;

public interface ProductRepo extends JpaRepository<ProductEntity, Long> {
    boolean existsByNameIgnoreCase(String name);

    List<ProductEntity> findByCategoryId(Long categoryId);

    List<ProductEntity> findByNameContainingIgnoreCase(String keyword);
}
