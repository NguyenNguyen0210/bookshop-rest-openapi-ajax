package com.hcmute.webshop.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.hcmute.webshop.domain.CategoryEntity;
import com.hcmute.webshop.dto.CategoryDto;
import com.hcmute.webshop.exception.DuplicateResourceException;
import com.hcmute.webshop.exception.ResourceNotFoundException;
import com.hcmute.webshop.repository.CategoryRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryManagerService {

    private final CategoryRepo categoryRepo;
    private final MediaStorageService mediaStorageService;

    @Transactional(readOnly = true)
    public List<CategoryDto> listAll(String keyword) {
        List<CategoryEntity> entities = StringUtils.hasText(keyword)
                ? categoryRepo.findByNameContainingIgnoreCase(keyword.trim())
                : categoryRepo.findAll(Sort.by(Sort.Direction.ASC, "id"));
        return entities.stream().map(CategoryDto::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto getOne(Long id) {
        CategoryEntity entity = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục ID = " + id));
        return CategoryDto.fromEntity(entity);
    }

    @Transactional
    public CategoryDto create(String name, MultipartFile iconFile) {
        if (!StringUtils.hasText(name)) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }
        String trimmedName = name.trim();
        if (categoryRepo.existsByNameIgnoreCase(trimmedName)) {
            throw new DuplicateResourceException("Danh mục '" + trimmedName + "' đã tồn tại");
        }

        String storedIcon = mediaStorageService.saveFile(iconFile);
        CategoryEntity entity = CategoryEntity.builder()
                .name(trimmedName)
                .iconPath(storedIcon)
                .build();

        return CategoryDto.fromEntity(categoryRepo.save(entity));
    }

    @Transactional
    public CategoryDto update(Long id, String name, MultipartFile iconFile) {
        CategoryEntity existing = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục ID = " + id));

        if (!StringUtils.hasText(name)) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }
        String trimmedName = name.trim();
        categoryRepo.findByNameIgnoreCase(trimmedName)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Tên danh mục '" + trimmedName + "' đã được sử dụng");
                });

        existing.setName(trimmedName);
        if (iconFile != null && !iconFile.isEmpty()) {
            existing.setIconPath(mediaStorageService.saveFile(iconFile));
        }

        return CategoryDto.fromEntity(categoryRepo.save(existing));
    }

    @Transactional
    public void remove(Long id) {
        CategoryEntity existing = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục ID = " + id));
        categoryRepo.delete(existing);
    }
}
