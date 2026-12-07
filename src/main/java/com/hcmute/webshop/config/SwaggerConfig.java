package com.hcmute.webshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI webShopOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Book & Study Store — RESTful API (Swagger 3)")
                        .version("v1.0")
                        .description("Tài liệu OpenAPI 3 / Swagger 3 cho hệ thống CRUD Category và Product kèm tải lên hình ảnh và AJAX.")
                        .license(new License().name("MIT License")));
    }
}
