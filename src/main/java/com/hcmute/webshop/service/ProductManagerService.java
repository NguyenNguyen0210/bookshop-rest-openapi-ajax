package com.hcmute.webshop.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.hcmute.webshop.domain.CategoryEntity;
import com.hcmute.webshop.domain.ProductEntity;
import com.hcmute.webshop.dto.ProductDto;
import com.hcmute.webshop.exception.DuplicateResourceException;
import com.hcmute.webshop.exception.ResourceNotFoundException;
import com.hcmute.webshop.repository.CategoryRepo;
import com.hcmute.webshop.repository.ProductRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductManagerService {

    private final ProductRepo productRepo;
    private final CategoryRepo categoryRepo;
    private final MediaStorageService mediaStorageService;

    @Transactional(readOnly = true)
    public List<ProductDto> listAll(String keyword, Long categoryId) {
        List<ProductEntity> items;
        if (categoryId != null) {
            items = productRepo.findByCategoryId(categoryId);
        } else if (StringUtils.hasText(keyword)) {
            items = productRepo.findByNameContainingIgnoreCase(keyword.trim());
        } else {
            items = productRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
        }
        return items.stream().map(ProductDto::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public ProductDto getOne(Long id) {
        ProductEntity entity = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID = " + id));
        return ProductDto.fromEntity(entity);
    }

    @Transactional
    public ProductDto create(String name, Double price, Integer quantity, Double discount,
            String description, Boolean active, Long categoryId, MultipartFile imageFile) {
        if (!StringUtils.hasText(name)) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        String trimmedName = name.trim();
        if (productRepo.existsByNameIgnoreCase(trimmedName)) {
            throw new DuplicateResourceException("Sản phẩm '" + trimmedName + "' đã tồn tại");
        }

        CategoryEntity category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Danh mục ID = " + categoryId + " không tồn tại"));

        String storedImage = mediaStorageService.saveFile(imageFile);

        ProductEntity entity = ProductEntity.builder()
                .name(trimmedName)
                .price(price)
                .quantity(quantity)
                .discount(discount != null ? discount : 0.0)
                .description(description != null ? description.trim() : "")
                .active(active != null ? active : Boolean.TRUE)
                .imagePath(storedImage)
                .category(category)
                .build();

        return ProductDto.fromEntity(productRepo.save(entity));
    }

    @Transactional
    public ProductDto update(Long id, String name, Double price, Integer quantity, Double discount,
            String description, Boolean active, Long categoryId, MultipartFile imageFile) {
        ProductEntity existing = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID = " + id));

        CategoryEntity category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Danh mục ID = " + categoryId + " không tồn tại"));

        existing.setName(name.trim());
        existing.setPrice(price);
        existing.setQuantity(quantity);
        existing.setDiscount(discount != null ? discount : 0.0);
        existing.setDescription(description != null ? description.trim() : "");
        existing.setActive(active != null ? active : Boolean.TRUE);
        existing.setCategory(category);

        if (imageFile != null && !imageFile.isEmpty()) {
            existing.setImagePath(mediaStorageService.saveFile(imageFile));
        }

        return ProductDto.fromEntity(productRepo.save(existing));
    }

    @Transactional
    public void remove(Long id) {
        ProductEntity existing = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID = " + id));
        productRepo.delete(existing);
    }
}
