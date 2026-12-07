package com.hcmute.webshop;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import com.hcmute.webshop.config.MediaProperties;
import com.hcmute.webshop.service.MediaStorageService;

@SpringBootApplication
@EnableConfigurationProperties(MediaProperties.class)
public class WebShopRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebShopRestApplication.class, args);
    }

    @Bean
    CommandLineRunner prepareUploadFolder(MediaStorageService mediaStorageService) {
        return args -> mediaStorageService.prepareDirectory();
    }
}
