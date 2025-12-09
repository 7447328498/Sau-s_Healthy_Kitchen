package com.ecom.service;

import com.ecom.model.OrderAddress;
import com.ecom.model.UserDtls;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    public void sendOrderConfirmationEmail(OrderAddress order, UserDtls user) {

        // Step 1: Validate order and address
        if (order == null) {
            System.out.println("⚠️ Missing order details, skipping email.");
            return;
        }

        if (order.getAddress() == null || order.getAddress().isEmpty()) {
            System.out.println("⚠️ Missing address details for order ID " + order.getId() + ", skipping email.");
            return;
        }

        // Step 2: Compose email
        String customerName = (user != null && user.getName() != null) ? user.getName() : order.getFullName();
        String customerEmail = (user != null && user.getEmail() != null) ? user.getEmail() : order.getEmail();

        String subject = "Order Confirmation - Order #" + order.getId();
        String body = "Hello " + customerName + ",\n\n" +
                      "Thank you for your order!\n" +
                      "Order ID: " + order.getId() + "\n" +
                      "Total Amount: " + order.getTotalAmount() + "\n" +
                      "Shipping Address: " + order.getAddress() + "\n\n" +
                      "We will notify you once your order is shipped.\n\n" +
                      "Best Regards,\nE-Commerce Team";

        // Step 3: Send email (replace with actual email logic)
        try {
            // mailSender.send(to=customerEmail, subject, body);
            System.out.println("✅ Email sent to " + customerEmail);
        } catch (Exception e) {
            System.out.println("❌ Failed to send email: " + e.getMessage());
        }
    }
}
