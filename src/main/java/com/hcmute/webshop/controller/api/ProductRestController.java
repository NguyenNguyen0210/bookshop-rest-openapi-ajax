package com.hcmute.webshop.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hcmute.webshop.dto.ApiEnvelope;
import com.hcmute.webshop.dto.ProductDto;
import com.hcmute.webshop.service.ProductManagerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "02. Product REST API", description = "CRUD quản lý Sản phẩm kèm upload hình ảnh")
public class ProductRestController {

    private final ProductManagerService productService;

    @GetMapping
    @Operation(summary = "Lấy danh sách sản phẩm (hỗ trợ tìm kiếm theo tên hoặc lọc theo danh mục)")
    public ResponseEntity<ApiEnvelope<List<ProductDto>>> getAll(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "categoryId", required = false) Long categoryId) {
        return ResponseEntity.ok(ApiEnvelope.ok("Tải danh sách sản phẩm thành công",
                productService.listAll(keyword, categoryId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết sản phẩm theo ID")
    public ResponseEntity<ApiEnvelope<ProductDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiEnvelope.ok("Tìm thấy sản phẩm", productService.getOne(id)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Thêm sản phẩm mới kèm upload ảnh")
    public ResponseEntity<ApiEnvelope<ProductDto>> create(
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam(value = "description", defaultValue = "") String description,
            @RequestParam(value = "active", defaultValue = "true") Boolean active,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        ProductDto created = productService.create(name, price, quantity, discount, description, active, categoryId, imageFile);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiEnvelope.ok("Thêm sản phẩm thành công", created));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật thông tin sản phẩm theo ID")
    public ResponseEntity<ApiEnvelope<ProductDto>> update(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam(value = "description", defaultValue = "") String description,
            @RequestParam(value = "active", defaultValue = "true") Boolean active,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        ProductDto updated = productService.update(id, name, price, quantity, discount, description, active, categoryId, imageFile);
        return ResponseEntity.ok(ApiEnvelope.ok("Cập nhật sản phẩm thành công", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa sản phẩm theo ID")
    public ResponseEntity<ApiEnvelope<Void>> delete(@PathVariable Long id) {
        productService.remove(id);
        return ResponseEntity.ok(ApiEnvelope.ok("Đã xóa sản phẩm ID = " + id, null));
    }
}
