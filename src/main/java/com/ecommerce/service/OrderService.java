package com.ecommerce.service;

import com.ecommerce.dto.OrderDTO;
import com.ecommerce.dto.OrderItemDTO;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final EmailService emailService;

    @Transactional
    public OrderDTO checkout(String userEmail) {
        return checkout(userEmail, false, PaymentMode.CREDIT_CARD.name());
    }

    @Transactional
    public OrderDTO checkout(String userEmail, boolean simulateFailure, String paymentModeValue) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // Validate stock
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity()) {
                throw new BadRequestException("Not enough stock for product: " + product.getName());
            }
        }

        PaymentStatus paymentStatus = simulateFailure ? PaymentStatus.FAILED : PaymentStatus.SUCCESS;
        OrderStatus orderStatus = simulateFailure ? OrderStatus.CANCELLED : OrderStatus.PLACED;

        PaymentMode paymentMode;
        try {
            paymentMode = PaymentMode.valueOf(paymentModeValue.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid payment mode");
        }

        Order order = Order.builder()
                .user(user)
                .totalAmount(cart.getTotalPrice())
                .orderDate(LocalDateTime.now())
                .paymentStatus(paymentStatus)
                .orderStatus(orderStatus)
                .paymentMode(paymentMode)
                .build();

        List<OrderItem> orderItems = cart.getItems().stream()
                .map(cartItem -> OrderItem.builder()
                        .order(order)
                        .product(cartItem.getProduct())
                        .quantity(cartItem.getQuantity())
                        .price(cartItem.getPrice())
                        .build())
                .collect(Collectors.toList());

        order.setItems(orderItems);

        // Only deduct stock and clear cart on successful payment
        if (paymentStatus == PaymentStatus.SUCCESS) {
            for (CartItem item : cart.getItems()) {
                Product product = item.getProduct();
                product.setStock(product.getStock() - item.getQuantity());
                productRepository.save(product);
            }

            cart.getItems().clear();
            cart.setTotalPrice(java.math.BigDecimal.ZERO);
            cartRepository.save(cart);
        }

        Order savedOrder = orderRepository.save(order);
        log.info("Order created: id={}, user={}, total={}, paymentStatus={}", savedOrder.getId(), userEmail, savedOrder.getTotalAmount(), paymentStatus);

        if (paymentStatus == PaymentStatus.SUCCESS) {
            emailService.sendOrderConfirmation(user.getEmail(), savedOrder);
        }

        return mapToOrderDTO(savedOrder);
    }

    public List<OrderDTO> getUserOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return orderRepository.findByUserId(user.getId()).stream()
                .map(this::mapToOrderDTO)
                .collect(Collectors.toList());
    }

    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return mapToOrderDTO(order);
    }

    @Transactional
    public OrderDTO updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        
        try {
            order.setOrderStatus(OrderStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid order status");
        }
        
        Order updatedOrder = orderRepository.save(order);
        return mapToOrderDTO(updatedOrder);
    }

    private OrderDTO mapToOrderDTO(Order order) {
        List<OrderItemDTO> items = order.getItems().stream()
                .map(item -> OrderItemDTO.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderDTO.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userEmail(order.getUser().getEmail())
                .totalAmount(order.getTotalAmount())
                .orderDate(order.getOrderDate())
                .paymentStatus(order.getPaymentStatus().name())
                .orderStatus(order.getOrderStatus().name())
                .paymentMode(order.getPaymentMode().name())
                .items(items)
                .build();
    }
}
