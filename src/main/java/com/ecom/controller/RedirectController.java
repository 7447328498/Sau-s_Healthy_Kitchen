package com.ecom.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RedirectController {

    @GetMapping("/go-to-cart")  // Changed URL to avoid conflict
    public String redirectCart() {
        return "redirect:/cart"; // Redirects safely to CartController
    }

    // You can add other redirects here if needed
}
