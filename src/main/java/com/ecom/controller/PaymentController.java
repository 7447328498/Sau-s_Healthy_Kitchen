package com.ecom.controller;

import com.ecom.model.Cart;
import com.ecom.model.UserDtls;
import com.ecom.service.CartService;
import com.ecom.service.RazorpayService;
import com.ecom.service.UserService;
import com.razorpay.RazorpayException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private RazorpayService razorpayService;

    @Autowired
    private CartService cartService;

    @Autowired
    private UserService userService;

    @Value("${razorpay.key_id}")
    private String razorpayKey;

    @Value("${app.packaging.charge:20.0}")
    private double packagingCharge;

    // ===== Checkout Page =====
    @GetMapping("/checkout")
    public String checkoutPage(Model model, Principal principal) {
        UserDtls user = userService.getUserByEmail(principal.getName());
        List<Cart> cartItems = cartService.getCartsByUser(user.getId());

        double subtotal = cartItems.stream()
                .mapToDouble(c -> (c.getProduct().getDiscountPrice() != null ?
                        c.getProduct().getDiscountPrice() :
                        c.getProduct().getPrice()) * c.getQuantity())
                .sum();
        double totalOrderPrice = subtotal + packagingCharge;

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("orderPrice", subtotal);
        model.addAttribute("totalOrderPrice", totalOrderPrice);
        model.addAttribute("razorpayKey", razorpayKey);

        return "checkout";
    }

    // ===== COD Order Confirm =====
    @PostMapping("/cod/confirm")
    @ResponseBody
    public Map<String, Object> confirmCodOrder(@RequestParam String name,
                                               @RequestParam String email,
                                               @RequestParam String address,
                                               @RequestParam String contact,
                                               @RequestParam String pincode,
                                               @RequestParam double amount) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Ensure email is always passed
            if (email == null || email.trim().isEmpty()) {
                email = "no-reply@shrinikaorganics.com";
            }

            int dbOrderId = razorpayService.saveOrder(name, address, contact, pincode, email, amount, "COD");
            razorpayService.sendOrderEmail(dbOrderId, email);

            response.put("status", "success");
            response.put("dbOrderId", dbOrderId);
            response.put("redirectUrl", "/payment/cod/success?dbOrderId=" + dbOrderId);
        } catch (Exception e) {
            logger.error("COD order confirmation failed", e);
            response.put("status", "error");
            response.put("message", "Failed to process COD order");
        }
        return response;
    }

    @GetMapping("/cod/success")
    public String codSuccess(@RequestParam Integer dbOrderId, Model model) {
        model.addAttribute("paymentId", "COD");
        model.addAttribute("dbOrderId", dbOrderId);
        return "payment_success";
    }

    // ===== Razorpay Order =====
    @PostMapping("/prepare-order")
    @ResponseBody
    public Map<String, Object> prepareOrder(@RequestBody Map<String, Object> req) throws RazorpayException {
        Map<String, Object> response = new HashMap<>();
        try {
            String name = (String) req.get("name");
            String email = (String) req.get("email");
            String address = (String) req.get("address");
            String contact = (String) req.get("contact");
            String pincode = (String) req.get("pincode");

            if (email == null || email.trim().isEmpty()) {
                email = "no-reply@shrinikaorganics.com";
            }

            double amount = Double.parseDouble(req.get("amount").toString());
            int amountInPaise = (int) (amount * 100);

            Map<String, Object> razorpayOrder = razorpayService.createOrder(amountInPaise, "INR",
                    "receipt_" + System.currentTimeMillis());
            int dbOrderId = razorpayService.saveOrder(name, address, contact, pincode, email, amount, "PENDING");

            response.put("razorpayOrderId", razorpayOrder.get("id"));
            response.put("amount", razorpayOrder.get("amount"));
            response.put("currency", razorpayOrder.get("currency"));
            response.put("dbOrderId", dbOrderId);
            response.put("email", email);

        } catch (Exception e) {
            logger.error("Failed to prepare Razorpay order", e);
            response.put("status", "error");
            response.put("message", "Invalid order details");
        }
        return response;
    }

    // ===== Confirm Online Payment =====
    @PostMapping("/online/confirm")
    @ResponseBody
    public Map<String, Object> confirmOnlinePayment(@RequestBody Map<String, Object> data) {
        Map<String, Object> result = new HashMap<>();
        try {
            String paymentId = (String) data.get("payment_id");
            String orderId = (String) data.get("order_id");
            String signature = (String) data.get("signature");

            Number dbOrderIdNum = (Number) data.get("dbOrderId");
            Integer dbOrderId = dbOrderIdNum != null ? dbOrderIdNum.intValue() : null;

            String email = (String) data.get("email");
            if (email == null || email.trim().isEmpty()) {
                email = "no-reply@shrinikaorganics.com";
            }

            // Verify Razorpay signature
            if (!razorpayService.verifySignature(paymentId, orderId, signature)) {
                result.put("status", "error");
                result.put("message", "Invalid payment signature");
                return result;
            }

            razorpayService.updateOrderPayment(paymentId, orderId, "PAID");

            if (dbOrderId != null) {
                razorpayService.sendOrderEmail(dbOrderId, email);
            }

            result.put("status", "success");
            result.put("dbOrderId", dbOrderId);
            result.put("paymentId", paymentId);

        } catch (Exception e) {
            logger.error("Online payment confirmation failed", e);
            result.put("status", "error");
            result.put("message", "Failed to confirm payment");
        }
        return result;
    }

    @GetMapping("/success")
    public String paymentSuccess(@RequestParam(required = false) String paymentId,
                                 @RequestParam(required = false) Integer dbOrderId,
                                 Model model) {
        model.addAttribute("paymentId", paymentId);
        model.addAttribute("dbOrderId", dbOrderId);
        return "payment_success";
    }
}
