package com.hcmute.webshop.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hcmute.webshop.domain.CategoryEntity;
import com.hcmute.webshop.domain.ProductEntity;
import com.hcmute.webshop.repository.CategoryRepo;
import com.hcmute.webshop.repository.ProductRepo;

@Configuration
public class SampleDataLoader {

    @Bean
    CommandLineRunner seedBookStoreData(CategoryRepo categoryRepo, ProductRepo productRepo) {
        return args -> {
            if (categoryRepo.count() > 0) {
                return;
            }
            CategoryEntity catDev = categoryRepo.save(CategoryEntity.builder()
                    .name("Sách Lập Trình")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/2702/2702134.png")
                    .build());
            CategoryEntity catBiz = categoryRepo.save(CategoryEntity.builder()
                    .name("Sách Kinh Tế & Kỹ Năng")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/3135/3135706.png")
                    .build());
            CategoryEntity catStationery = categoryRepo.save(CategoryEntity.builder()
                    .name("Văn Phòng Phẩm")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/2972/2972185.png")
                    .build());
            CategoryEntity catDesk = categoryRepo.save(CategoryEntity.builder()
                    .name("Phụ Kiện Góc Học Tập")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/3039/3039386.png")
                    .build());

            productRepo.save(ProductEntity.builder()
                    .name("Clean Code — Mã Sạch")
                    .price(285000.0).quantity(45).discount(10.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400")
                    .description("Cẩm nang viết mã sạch kinh điển của Robert C. Martin dành cho kỹ sư phần mềm.")
                    .category(catDev).build());

            productRepo.save(ProductEntity.builder()
                    .name("Spring Boot in Action (3rd Edition)")
                    .price(420000.0).quantity(30).discount(5.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400")
                    .description("Hướng dẫn thực chiến xây dựng REST API, JPA và Microservices trên Spring Boot 3.")
                    .category(catDev).build());

            productRepo.save(ProductEntity.builder()
                    .name("Tư Duy Nhanh Và Chậm")
                    .price(198000.0).quantity(60).discount(15.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400")
                    .description("Tác phẩm đoạt giải Nobel của Daniel Kahneman về hai hệ thống tư duy của con người.")
                    .category(catBiz).build());

            productRepo.save(ProductEntity.builder()
                    .name("Sổ Tay Bìa Da Dot-Grid A5")
                    .price(85000.0).quantity(120).discount(0.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1531346878377-a5be20888e57?w=400")
                    .description("Giấy kem 100gsm chống lem mực, phù hợp ghi chép Bullet Journal và học tập.")
                    .category(catStationery).build());

            productRepo.save(ProductEntity.builder()
                    .name("Đèn Bàn LED Chống Cận Thông Minh")
                    .price(540000.0).quantity(25).discount(12.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=400")
                    .description("3 chế độ ánh sáng tự nhiên, cảm ứng chạm, bảo vệ mắt khi đọc sách ban đêm.")
                    .category(catDesk).build());

            productRepo.save(ProductEntity.builder()
                    .name("Bàn Phím Cơ Không Dây 75% Low-Profile")
                    .price(1650000.0).quantity(18).discount(8.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400")
                    .description("Switch êm ái, kết nối Bluetooth đa thiết bị, thiết kế tối giản cho lập trình viên.")
                    .category(catDesk).build());
        };
    }
}
