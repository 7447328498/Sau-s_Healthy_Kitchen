// =======================
// 1. NEW FILE: WhatsAppService.java
// Location: com/ecom/service/WhatsAppService.java
// =======================

package com.ecom.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class WhatsAppService {

    private static final Logger logger = LoggerFactory.getLogger(WhatsAppService.class);

    @Value("${twilio.account_sid}")
    private String accountSid;

    @Value("${twilio.auth_token}")
    private String authToken;

    @Value("${twilio.phone_number}")
    private String twilioPhoneNumber;

    @PostConstruct
    public void init() {
        try {
            Twilio.init(accountSid, authToken);
            logger.info("✅ Twilio WhatsApp initialized successfully");
        } catch (Exception e) {
            logger.error("❌ Failed to initialize Twilio: {}", e.getMessage());
        }
    }

    /**
     * Send WhatsApp order confirmation message
     */
    public void sendOrderConfirmation(int orderId, String customerName, String contact, 
                                     double amount, String paymentType) {
        if (contact == null || contact.trim().isEmpty()) {
            logger.warn("⚠️ No contact number provided for order {}", orderId);
            return;
        }

        try {
            String messageBody = buildOrderConfirmationMessage(orderId, customerName, amount, paymentType);
            String formattedNumber = formatPhoneNumber(contact);

            Message message = Message.creator(
                new PhoneNumber("whatsapp:" + formattedNumber),
                new PhoneNumber("whatsapp:" + twilioPhoneNumber),
                messageBody
            ).create();

            logger.info("✅ WhatsApp sent successfully to {} - Message SID: {}", contact, message.getSid());
        } catch (Exception e) {
            logger.error("❌ Failed to send WhatsApp to {}: {}", contact, e.getMessage());
            // Don't throw exception - we don't want payment to fail due to WhatsApp error
        }
    }

    /**
     * Build the WhatsApp message content
     */
    private String buildOrderConfirmationMessage(int orderId, String customerName, 
                                                 double amount, String paymentType) {
        return String.format(
            "🌿 *Sau's Healthy Kitchen - Order Confirmation* 🌿\n\n" +
            "Hi %s!\n\n" +
            "✅ Your order has been confirmed successfully!\n\n" +
            "📦 *Order Details:*\n" +
            "Order ID: #%d\n" +
            "Payment Type: %s\n" +
            "Total Amount: ₹%.2f\n\n" +
            "Your fresh organic products will be delivered soon! 🥗🌱\n\n" +
            "Thank you for choosing Sau's Healthy Kitchen!\n\n" +
            "For queries, contact: sauskitchen123@gmail.com",
            customerName, orderId, paymentType, amount
        );
    }

    /**
     * Format phone number to international format
     */
    private String formatPhoneNumber(String phone) {
        // Remove all non-numeric characters
        phone = phone.replaceAll("[^0-9]", "");
        
        // If it's a 10-digit Indian number, add +91
        if (phone.length() == 10) {
            phone = "91" + phone;
        }
        // If it starts with 91 but no +, add +
        if (phone.startsWith("91") && phone.length() == 12) {
            phone = "+" + phone;
        }
        // If it doesn't start with +, add it
        if (!phone.startsWith("+")) {
            phone = "+" + phone;
        }
        
        return phone;
    }

    /**
     * Send custom WhatsApp message (for testing or other purposes)
     */
    public void sendCustomMessage(String contact, String message) {
        try {
            String formattedNumber = formatPhoneNumber(contact);
            
            Message msg = Message.creator(
                new PhoneNumber("whatsapp:" + formattedNumber),
                new PhoneNumber("whatsapp:" + twilioPhoneNumber),
                message
            ).create();

            logger.info("✅ Custom WhatsApp sent - SID: {}", msg.getSid());
        } catch (Exception e) {
            logger.error("❌ Failed to send custom WhatsApp: {}", e.getMessage());
        }
    }
}
