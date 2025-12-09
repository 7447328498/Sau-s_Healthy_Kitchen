package com.ecom.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    /**
     * Handles GET requests to /login. 
     * This is the URL configured in SecurityConfig.java via .loginPage("/login").
     * It returns the 'login' view (which corresponds to your login.html template).
     * * NOTE: This method must be the ONLY mapping for /login or /signin in your entire application 
     * to resolve the "Ambiguous mapping" error.
     * * @return The name of the Thymeleaf template (e.g., "login" for login.html).
     */
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // You can add mappings for registration, forgot password, etc., here later if needed.
}
