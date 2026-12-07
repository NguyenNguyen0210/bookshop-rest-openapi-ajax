package com.hcmute.webshop.domain;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tbl_products")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long id;

    @Column(name = "product_name", nullable = false, columnDefinition = "nvarchar(300) not null")
    private String name;

    @Column(name = "unit_price", nullable = false)
    private Double price;

    @Column(name = "stock_qty", nullable = false)
    private Integer quantity;

    @Column(name = "discount_percent", nullable = false)
    private Double discount;

    @Column(name = "thumbnail_path", length = 300)
    private String imagePath;

    @Column(name = "summary", columnDefinition = "nvarchar(600)")
    private String description;

    @Column(name = "active_status", nullable = false)
    private Boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.active == null) {
            this.active = Boolean.TRUE;
        }
        if (this.discount == null) {
            this.discount = 0.0;
        }
    }
}
