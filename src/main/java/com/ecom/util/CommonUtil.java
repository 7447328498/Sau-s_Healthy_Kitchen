package com.ecom.util;

import java.io.UnsupportedEncodingException;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.service.UserService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class CommonUtil {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserService userService;

    public Boolean sendMail(String url, String recipientEmail)
            throws UnsupportedEncodingException, MessagingException {

        if (recipientEmail == null || recipientEmail.trim().isEmpty()) {
            System.out.println("⚠️ Email not provided for password reset — skipping email send.");
            return false;
        }

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        helper.setFrom("daspabitra55@gmail.com", "Shopping Cart");
        helper.setTo(recipientEmail);

        String content = "<p>Hello,</p>"
                + "<p>You have requested to reset your password.</p>"
                + "<p>Click the link below to change your password:</p>"
                + "<p><a href=\"" + url + "\">Change my password</a></p>";

        helper.setSubject("Password Reset");
        helper.setText(content, true);
        mailSender.send(message);
        return true;
    }

    public static String generateUrl(HttpServletRequest request) {
        String siteUrl = request.getRequestURL().toString();
        return siteUrl.replace(request.getServletPath(), "");
    }

    public Boolean sendMailForProductOrder(ProductOrder order, String status) throws Exception {

        if (order == null || order.getOrderAddress() == null) {
            System.out.println("⚠️ Missing order or address details, skipping email.");
            return false;
        }

        String firstName = safe(order.getOrderAddress().getFirstName());
        String email = safe(order.getOrderAddress().getEmail());
        String productName = (order.getProduct() != null) ? safe(order.getProduct().getTitle()) : "N/A";
        String category = (order.getProduct() != null) ? safe(order.getProduct().getCategory()) : "N/A";
        String quantity = (order.getQuantity() != null) ? order.getQuantity().toString() : "0";
        String price = (order.getPrice() != null) ? order.getPrice().toString() : "0";

        // ✅ FIX: Convert Enum -> String
        String paymentType = safe(
                order.getPaymentType() != null ? order.getPaymentType().name() : ""
        );

        String orderStatus = safe(status);

        String msg = "<p>Hello [[name]],</p>"
                + "<p>Thank you! Your order status is now: <b>[[orderStatus]]</b>.</p>"
                + "<p><b>Product Details:</b></p>"
                + "<p>Product: [[productName]]</p>"
                + "<p>Category: [[category]]</p>"
                + "<p>Quantity: [[quantity]]</p>"
                + "<p>Price: ₹[[price]]</p>"
                + "<p>Payment Type: [[paymentType]]</p>"
                + "<br><p>🍲 <b>Sau's Healthy Kitchen</b> — Freshly cooked and served with love ❤️</p>";

        msg = msg.replace("[[name]]", firstName)
                .replace("[[orderStatus]]", orderStatus)
                .replace("[[productName]]", productName)
                .replace("[[category]]", category)
                .replace("[[quantity]]", quantity)
                .replace("[[price]]", price)
                .replace("[[paymentType]]", paymentType);

        if (email == null || email.trim().isEmpty()) {
            System.out.println("⚠️ No user email found — sending order details to admin.");
            email = "ankitasshindeunomaxitservices@gmail.com";
        }

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        helper.setFrom("daspabitra55@gmail.com", "Sau's Healthy Kitchen");
        helper.setTo(email);
        helper.setSubject("Order Confirmation - Sau's Healthy Kitchen");
        helper.setText(msg, true);

        mailSender.send(message);
        System.out.println("✅ Order email sent successfully to " + email);
        return true;
    }

    public UserDtls getLoggedInUserDetails(Principal p) {
        String email = p.getName();
        return userService.getUserByEmail(email);
    }

    // Helper: avoid null
    private String safe(String value) {
        return (value == null) ? "" : value.trim();
    }
}
