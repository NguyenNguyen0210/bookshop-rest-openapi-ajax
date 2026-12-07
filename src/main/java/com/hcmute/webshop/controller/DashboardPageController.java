package com.hcmute.webshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardPageController {

    @GetMapping("/")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/manage/categories")
    public String manageCategories() {
        return "manage-categories";
    }

    @GetMapping("/manage/products")
    public String manageProducts() {
        return "manage-products";
    }
}
