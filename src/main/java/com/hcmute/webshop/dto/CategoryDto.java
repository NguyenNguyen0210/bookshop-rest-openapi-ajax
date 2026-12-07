package com.hcmute.webshop.dto;

import com.hcmute.webshop.domain.CategoryEntity;

public record CategoryDto(
        Long id,
        String name,
        String iconPath,
        int productCount) {

    public static CategoryDto fromEntity(CategoryEntity entity) {
        int count = (entity.getProducts() != null) ? entity.getProducts().size() : 0;
        return new CategoryDto(entity.getId(), entity.getName(), entity.getIconPath(), count);
    }
}
