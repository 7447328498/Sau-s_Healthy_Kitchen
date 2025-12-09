
package com.ecom.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class RazorpayService {

    @Value("${razorpay.key_id}")
    private String razorpayKey;

    @Value("${razorpay.secret_key}")
    private String razorpaySecret;

    private RazorpayClient razorpayClient;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private WhatsAppService whatsAppService; // NEW: WhatsApp service

    // Store order details for WhatsApp sending
    private Map<Integer, OrderDetails> orderCache = new HashMap<>();

    @PostConstruct
    public void init() throws RazorpayException {
        if (razorpayKey == null || razorpayKey.isEmpty() || razorpaySecret == null || razorpaySecret.isEmpty()) {
            throw new IllegalStateException("❌ Razorpay keys are missing! Check application.properties");
        }
        razorpayClient = new RazorpayClient(razorpayKey, razorpaySecret);
        System.out.println("✅ Razorpay client initialized successfully with Key: " + razorpayKey);
    }

    // Create Razorpay order
    public Map<String, Object> createOrder(int amount, String currency, String receipt) throws RazorpayException {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount); // amount in paise
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", receipt);
        orderRequest.put("payment_capture", 1);

        Order order = razorpayClient.orders.create(orderRequest);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.get("id"));
        response.put("amount", order.get("amount"));
        response.put("currency", order.get("currency"));
        response.put("status", order.get("status"));
        return response;
    }

    // UPDATED: Save order with contact details
    public int saveOrder(String name, String address, String contact, String pincode, 
                        String email, double amount, String paymentType) {
        System.out.println("💾 Saving order: " + name + ", " + email + ", " + amount + ", " + paymentType);
        int orderId = (int) (Math.random() * 10000); // Mock DB order ID
        
        // Store order details in cache for later WhatsApp sending
        orderCache.put(orderId, new OrderDetails(name, contact, amount, paymentType));
        
        return orderId;
    }

    // Update payment status
    public void updateOrderPayment(String paymentId, String orderId, String status) {
        System.out.println("✅ Payment updated -> PaymentId: " + paymentId + ", OrderId: " + orderId + ", Status: " + status);
    }

    // UPDATED: Send confirmation email AND WhatsApp
    public void sendOrderEmail(int dbOrderId, String email) {
        // Send Email
        if (email != null && !email.trim().isEmpty()) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(email.trim());
                message.setSubject("🛒 Sau's Healthy Kitchen – Order Confirmation #" + dbOrderId);
                message.setText("Hello,\n\nThank you for shopping with Sau's Healthy Kitchen!\n" +
                               "Order ID: " + dbOrderId + "\n\nYour order is being processed.\n\n" +
                               "Team Shrinika Organics");

                mailSender.send(message);
                System.out.println("📧 Confirmation email sent to: " + email);
            } catch (Exception e) {
                System.err.println("❌ Failed to send confirmation email: " + e.getMessage());
            }
        }

        // NEW: Send WhatsApp message
        OrderDetails orderDetails = orderCache.get(dbOrderId);
        if (orderDetails != null && orderDetails.contact != null && !orderDetails.contact.trim().isEmpty()) {
            try {
                whatsAppService.sendOrderConfirmation(
                    dbOrderId, 
                    orderDetails.name, 
                    orderDetails.contact, 
                    orderDetails.amount, 
                    orderDetails.paymentType
                );
                System.out.println("📱 WhatsApp confirmation sent to: " + orderDetails.contact);
            } catch (Exception e) {
                System.err.println("❌ Failed to send WhatsApp: " + e.getMessage());
            }
        }
    }

    // Verify Razorpay signature
    public boolean verifySignature(String paymentId, String orderId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(razorpaySecret.getBytes(), "HmacSHA256"));
            byte[] hash = mac.doFinal(payload.getBytes());
            String generatedSignature = Base64.getEncoder().encodeToString(hash);
            return generatedSignature.equals(signature);
        } catch (Exception e) {
            System.err.println("❌ Signature verification failed: " + e.getMessage());
            return false;
        }
    }

    // Inner class to store order details
    private static class OrderDetails {
        String name;
        String contact;
        double amount;
        String paymentType;

        OrderDetails(String name, String contact, double amount, String paymentType) {
            this.name = name;
            this.contact = contact;
            this.amount = amount;
            this.paymentType = paymentType;
        }
    }
}