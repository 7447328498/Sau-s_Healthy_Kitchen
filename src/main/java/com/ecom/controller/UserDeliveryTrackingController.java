package com.ecom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.ecom.model.DeliveryTracking;
import com.ecom.service.DeliveryTrackingService;

@Controller
@RequestMapping("/user")
public class UserDeliveryTrackingController {

    @Autowired
    private DeliveryTrackingService trackingService;

    @GetMapping("/track-order")
    public String trackOrderPage() {
        return "user/track-order";
    }

    @PostMapping("/track-order")
    public String trackOrder(@RequestParam String orderId, Model model) {
        List<DeliveryTracking> history = trackingService.getTrackingHistory(orderId);
        model.addAttribute("trackingHistory", history);
        model.addAttribute("orderId", orderId);
        return "user/track-order-result";
    }
}
