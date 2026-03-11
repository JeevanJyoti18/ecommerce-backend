package com.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {
    private Long id;
    private Long userId;
    private String userEmail;
    private BigDecimal totalAmount;
    private LocalDateTime orderDate;
    private String paymentStatus;
    private String orderStatus;
    private String paymentMode;
    private List<OrderItemDTO> items;
}
