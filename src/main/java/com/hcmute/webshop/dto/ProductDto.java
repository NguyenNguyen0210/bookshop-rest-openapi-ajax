package com.hcmute.webshop.dto;

import java.time.LocalDateTime;

import com.hcmute.webshop.domain.ProductEntity;

public record ProductDto(
        Long id,
        String name,
        Double price,
        Integer quantity,
        Double discount,
        String imagePath,
        String description,
        Boolean active,
        LocalDateTime createdAt,
        Long categoryId,
        String categoryName) {

    public static ProductDto fromEntity(ProductEntity entity) {
        Long catId = entity.getCategory() != null ? entity.getCategory().getId() : null;
        String catName = entity.getCategory() != null ? entity.getCategory().getName() : null;
        return new ProductDto(
                entity.getId(),
                entity.getName(),
                entity.getPrice(),
                entity.getQuantity(),
                entity.getDiscount(),
                entity.getImagePath(),
                entity.getDescription(),
                entity.getActive(),
                entity.getCreatedAt(),
                catId,
                catName);
    }
}
