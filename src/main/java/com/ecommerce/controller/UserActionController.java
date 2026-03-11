package com.ecommerce.controller;

import com.ecommerce.dto.UserActionDTO;
import com.ecommerce.service.UserActionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-actions")
@RequiredArgsConstructor
public class UserActionController {

    private final UserActionService userActionService;

    @PostMapping
    public ResponseEntity<Void> recordAction(@RequestBody UserActionDTO dto, Authentication authentication) {
        String email = authentication.getName();
        userActionService.recordAction(dto, email);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserActionDTO>> getAllActions() {
        return ResponseEntity.ok(userActionService.getAllActions());
    }
}

