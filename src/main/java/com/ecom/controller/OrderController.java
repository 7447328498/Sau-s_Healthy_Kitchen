package com.ecom.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.service.OrderService;
import com.ecom.service.UserService;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @GetMapping("/my-orders")
    public String getMyOrders(Model model, Principal principal) {

        // Logged-in user fetch
        UserDtls user = userService.getUserByEmail(principal.getName());

        // Fetch orders by user id
        List<ProductOrder> orders = orderService.getOrdersByUser(user.getId());

        model.addAttribute("orders", orders);

        return "my_orders"; // Thymeleaf page name
    }
}
