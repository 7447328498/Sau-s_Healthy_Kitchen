package com.ecom.controller;

import com.ecom.service.WhatsAppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class WhatsAppTestController {

    @Autowired
    private WhatsAppService whatsAppService;

    /**
     * Test endpoint to send WhatsApp message
     * Usage: POST http://localhost:8080/api/test/whatsapp
     * Body: { "phone": "9999999999", "name": "Test Customer" }
     */
    @PostMapping("/whatsapp")
    public Map<String, Object> testWhatsApp(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String phone = request.get("phone");
            String name = request.getOrDefault("name", "Customer");

            whatsAppService.sendOrderConfirmation(12345, name, phone, 500.0, "TEST");
            
            response.put("status", "success");
            response.put("message", "WhatsApp sent to " + phone);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
        }
        return response;
    }
}