package com.ecommerce.service;

import com.ecommerce.dto.UserActionDTO;
import com.ecommerce.entity.User;
import com.ecommerce.entity.UserAction;
import com.ecommerce.repository.UserActionRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserActionService {

    private final UserActionRepository userActionRepository;
    private final UserRepository userRepository;

    public void recordAction(UserActionDTO dto, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElse(null);

        UserAction action = UserAction.builder()
                .userId(user != null ? user.getId() : null)
                .userEmail(userEmail)
                .productId(dto.getProductId())
                .productName(dto.getProductName())
                .actionType(dto.getActionType())
                .timestamp(LocalDateTime.now())
                .build();

        userActionRepository.save(action);
    }

    public List<UserActionDTO> getAllActions() {
        return userActionRepository.findAll().stream()
                .map(action -> UserActionDTO.builder()
                        .id(action.getId())
                        .userId(action.getUserId())
                        .userEmail(action.getUserEmail())
                        .productId(action.getProductId())
                        .productName(action.getProductName())
                        .actionType(action.getActionType())
                        .timestamp(action.getTimestamp())
                        .build())
                .collect(Collectors.toList());
    }
}

