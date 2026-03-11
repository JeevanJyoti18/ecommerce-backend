package com.ecommerce.service;

import com.ecommerce.dto.OrderDTO;
import com.ecommerce.entity.*;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Cart cart;
    private Product product;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("user@test.com");

        product = new Product();
        product.setId(2L);
        product.setName("Laptop");
        product.setPrice(BigDecimal.valueOf(1000));
        product.setStock(5);

        cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setProduct(product);
        cartItem.setQuantity(1);
        cartItem.setPrice(product.getPrice());

        cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>(List.of(cartItem)));
        cart.setTotalPrice(BigDecimal.valueOf(1000));
    }

    @Test
    void checkout_Success() {
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        
        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setUser(user);
        savedOrder.setTotalAmount(BigDecimal.valueOf(1000));
        savedOrder.setOrderDate(LocalDateTime.now());
        savedOrder.setPaymentStatus(PaymentStatus.SUCCESS);
        savedOrder.setOrderStatus(OrderStatus.PLACED);
        savedOrder.setPaymentMode(PaymentMode.CREDIT_CARD);
        savedOrder.setItems(new ArrayList<>());
        
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        OrderDTO result = orderService.checkout("user@test.com");

        assertNotNull(result);
        assertEquals("user@test.com", result.getUserEmail());
        assertEquals("SUCCESS", result.getPaymentStatus());
        assertEquals(4, product.getStock()); // Stock reduced
        
        verify(orderRepository).save(any(Order.class));
        verify(productRepository).save(product);
        verify(cartRepository).save(cart);
        assertTrue(cart.getItems().isEmpty()); // Cart cleared
    }
}
