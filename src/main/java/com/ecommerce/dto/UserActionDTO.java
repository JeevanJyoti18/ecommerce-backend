package com.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserActionDTO {

    private Long id;
    private Long userId;
    private String userEmail;
    private Long productId;
    private String productName;
    private String actionType;
    private LocalDateTime timestamp;
}

