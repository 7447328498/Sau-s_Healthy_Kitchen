package com.ecom.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecom.model.Product;
import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.service.OrderService;
import com.ecom.service.ProductService;
import com.ecom.service.UserService;
import com.ecom.util.OrderStatus; // <-- your external enum

@Controller
public class ReportController {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    // ------------------------ PRODUCT REPORT ------------------------
    @GetMapping("/admin/reports/products")
    public String productReport(Model model) {

        List<Product> products = productService.getAllProducts();

        long activeProducts = products.stream()
                .filter(p -> p.getIsActive() != null && p.getIsActive())
                .count();

        long inactiveProducts = products.size() - activeProducts;

        // Category-wise Count (null category handled)
        Map<String, Long> categoryWiseCount = products.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCategory() != null ? p.getCategory() : "Uncategorized",
                        Collectors.counting()
                ));

        model.addAttribute("products", products);
        model.addAttribute("activeProducts", activeProducts);
        model.addAttribute("inactiveProducts", inactiveProducts);
        model.addAttribute("categoryWiseCount", categoryWiseCount);

        return "admin/reports_products";
    }

    // ------------------------ USER REPORT ------------------------
    @GetMapping("/admin/reports/users")
    public String userReport(Model model) {

        List<UserDtls> users = userService.getAllUsers();

        long activeUsers = users.stream()
                .filter(u -> u.getIsEnable() != null && u.getIsEnable())
                .count();

        long inactiveUsers = users.size() - activeUsers;

        // Role-wise Count (null role handled)
        Map<String, Long> roleWiseCount = users.stream()
                .collect(Collectors.groupingBy(
                        u -> u.getRole() != null ? u.getRole() : "No Role",
                        Collectors.counting()
                ));

        model.addAttribute("users", users);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("inactiveUsers", inactiveUsers);
        model.addAttribute("roleWiseCount", roleWiseCount);

        return "admin/reports_users";
    }

    // ------------------------ ORDER REPORT ------------------------
    @GetMapping("/admin/reports/orders")
    public String orderReport(Model model) {

        List<ProductOrder> orders = orderService.getAllOrders();

        // Safely count completed orders
        long completedOrders = orders.stream()
                .filter(o -> o.getStatus() != null &&
                             (o.getStatus() == OrderStatus.DELIVERED || o.getStatus() == OrderStatus.SUCCESS))
                .count();

        long pendingOrders = orders.size() - completedOrders;

        // Safely calculate total revenue
        BigDecimal totalRevenue = orders.stream()
                .map(ProductOrder::getPrice)
                .filter(price -> price != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Orders per date (null dates handled)
        Map<LocalDate, Long> orderPerDate = orders.stream()
                .filter(o -> o.getOrderDate() != null)
                .collect(Collectors.groupingBy(
                        ProductOrder::getOrderDate,
                        Collectors.counting()
                ));

        model.addAttribute("orders", orders);
        model.addAttribute("completedOrders", completedOrders);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("orderPerDate", orderPerDate);

        return "admin/reports_orders";
    }

    // ------------------------ SALES REPORT ------------------------
    @GetMapping("/admin/reports/sales")
    public String salesReport(Model model) {

        List<ProductOrder> orders = orderService.getAllOrders();

        BigDecimal totalRevenue = orders.stream()
                .map(ProductOrder::getPrice)
                .filter(price -> price != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalOrders = orders.size();

        long completedOrders = orders.stream()
                .filter(o -> o.getStatus() != null &&
                             (o.getStatus() == OrderStatus.DELIVERED || o.getStatus() == OrderStatus.SUCCESS))
                .count();

        long pendingOrders = totalOrders - completedOrders;

        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("completedOrders", completedOrders);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("orders", orders);

        return "admin/reports_sales";
    }
}
