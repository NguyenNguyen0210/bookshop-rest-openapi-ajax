package com.hcmute.webshop;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class WebShopRestApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void openApiDocumentationShouldExposeEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/categories']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/products']").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void fullCrudLifecycleForCategoryAndProduct() throws Exception {
        // Create Category
        MockMultipartFile icon = new MockMultipartFile("iconFile", "book.png", "image/png", "png-data".getBytes());
        String catJson = mockMvc.perform(multipart("/api/v1/categories")
                        .file(icon)
                        .param("name", "Sách Ngoại Ngữ Test"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.name", is("Sách Ngoại Ngữ Test")))
                .andReturn().getResponse().getContentAsString();

        long catId = objectMapper.readTree(catJson).path("data").path("id").asLong();

        // Update Category
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/categories/" + catId)
                        .param("name", "Sách Ngoại Ngữ Updated"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is("Sách Ngoại Ngữ Updated")));

        // Create Product
        MockMultipartFile img = new MockMultipartFile("imageFile", "cover.jpg", "image/jpeg", "jpg-data".getBytes());
        String prodJson = mockMvc.perform(multipart("/api/v1/products")
                        .file(img)
                        .param("name", "English Grammar in Use")
                        .param("price", "215000")
                        .param("quantity", "35")
                        .param("discount", "10")
                        .param("description", "Sách ngữ pháp tiếng Anh Cambridge")
                        .param("active", "true")
                        .param("categoryId", String.valueOf(catId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name", is("English Grammar in Use")))
                .andReturn().getResponse().getContentAsString();

        long prodId = objectMapper.readTree(prodJson).path("data").path("id").asLong();

        // Update Product
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/products/" + prodId)
                        .param("name", "English Grammar 5th Edition")
                        .param("price", "230000")
                        .param("quantity", "40")
                        .param("discount", "5")
                        .param("description", "Bản mới nhất")
                        .param("active", "true")
                        .param("categoryId", String.valueOf(catId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is("English Grammar 5th Edition")));

        // Delete Product & Category
        mockMvc.perform(delete("/api/v1/products/" + prodId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(delete("/api/v1/categories/" + catId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    void thymeleafDashboardPagesShouldRender() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/manage/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/manage/products")).andExpect(status().isOk());
    }
}
