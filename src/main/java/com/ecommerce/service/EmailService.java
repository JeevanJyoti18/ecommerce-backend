package com.ecommerce.service;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${ecommerce.mail.from:noreply@example.com}")
    private String fromEmail;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public void sendOrderConfirmation(String toEmail, Order order) {
        String subject = "Order Confirmation #" + order.getId();
        String body = buildOrderConfirmationHtml(order);

        if (mailSender == null || mailUsername == null || mailUsername.isBlank()) {
            log.info("Mail not configured. Skipping real email. Order confirmation for order #{} to {} - Total: {}",
                    order.getId(), toEmail, order.getTotalAmount());
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
            log.info("Order confirmation email sent to {} for order #{}", toEmail, order.getId());
        } catch (MessagingException e) {
            log.error("Failed to send order confirmation email to {} for order #{}: {}",
                    toEmail, order.getId(), e.getMessage());
        }
    }

    private String buildOrderConfirmationHtml(Order order) {
        String items = order.getItems().stream()
                .map(this::formatOrderItem)
                .collect(Collectors.joining());

        String date = order.getOrderDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));

        return """
            <h2>Thank you for your order!</h2>
            <p>Your order has been confirmed.</p>
            <p><strong>Order ID:</strong> #%d</p>
            <p><strong>Date:</strong> %s</p>
            <p><strong>Payment:</strong> %s</p>
            <p><strong>Status:</strong> %s</p>
            <h3>Order Summary</h3>
            <table border="1" cellpadding="8" cellspacing="0" style="border-collapse: collapse;">
            <tr><th>Product</th><th>Qty</th><th>Price</th></tr>
            %s
            </table>
            <p><strong>Total: $%s</strong></p>
            """.formatted(
                order.getId(),
                date,
                order.getPaymentMode(),
                order.getOrderStatus(),
                items,
                order.getTotalAmount().toString()
        );
    }

    private String formatOrderItem(OrderItem item) {
        return "<tr><td>%s</td><td>%d</td><td>$%s</td></tr>"
                .formatted(item.getProduct().getName(), item.getQuantity(), item.getPrice());
    }
}

