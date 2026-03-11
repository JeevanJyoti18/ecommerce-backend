package com.ecommerce.service;

import com.ecommerce.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    public void sendOrderConfirmation(String toEmail, Order order) {
        // Simple log-based "email" notification for local/dev environments.
        log.info("Sending order confirmation email to {} for order id={}, totalAmount={}, status={}",
                toEmail,
                order.getId(),
                order.getTotalAmount(),
                order.getOrderStatus());
    }
}

