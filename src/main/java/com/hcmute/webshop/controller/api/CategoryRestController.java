package com.hcmute.webshop.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hcmute.webshop.dto.ApiEnvelope;
import com.hcmute.webshop.dto.CategoryDto;
import com.hcmute.webshop.service.CategoryManagerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "01. Category REST API", description = "CRUD quản lý Danh mục kèm upload ảnh icon")
public class CategoryRestController {

    private final CategoryManagerService categoryService;

    @GetMapping
    @Operation(summary = "Lấy danh sách danh mục (hỗ trợ lọc theo từ khóa)")
    public ResponseEntity<ApiEnvelope<List<CategoryDto>>> getAll(
            @RequestParam(value = "keyword", required = false) String keyword) {
        return ResponseEntity.ok(ApiEnvelope.ok("Tải danh sách danh mục thành công", categoryService.listAll(keyword)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết một danh mục theo ID")
    public ResponseEntity<ApiEnvelope<CategoryDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiEnvelope.ok("Tìm thấy danh mục", categoryService.getOne(id)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Tạo mới danh mục (hỗ trợ upload icon)")
    public ResponseEntity<ApiEnvelope<CategoryDto>> create(
            @RequestParam("name") String name,
            @RequestParam(value = "iconFile", required = false) MultipartFile iconFile) {
        CategoryDto created = categoryService.create(name, iconFile);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiEnvelope.ok("Tạo danh mục mới thành công", created));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật thông tin danh mục theo ID")
    public ResponseEntity<ApiEnvelope<CategoryDto>> update(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam(value = "iconFile", required = false) MultipartFile iconFile) {
        CategoryDto updated = categoryService.update(id, name, iconFile);
        return ResponseEntity.ok(ApiEnvelope.ok("Cập nhật danh mục thành công", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa danh mục theo ID")
    public ResponseEntity<ApiEnvelope<Void>> delete(@PathVariable Long id) {
        categoryService.remove(id);
        return ResponseEntity.ok(ApiEnvelope.ok("Đã xóa danh mục ID = " + id, null));
    }
}
