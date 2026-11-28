package com.financebackend.financebackend.controller;

import com.financebackend.financebackend.dto.FinanceItemRequestDTO;
import com.financebackend.financebackend.dto.FinanceItemResponseDTO;
import com.financebackend.financebackend.service.FinanceItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/items")
public class FinanceItemController {

    private final FinanceItemService financeItemService;

    public FinanceItemController(FinanceItemService financeItemService) {
        this.financeItemService = financeItemService;
    }

    @PostMapping
    public ResponseEntity<List<FinanceItemResponseDTO>> createItem(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid FinanceItemRequestDTO request) {
        UUID userId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");//UUID.fromString(jwt.getSubject()); // Keycloak user id
        return ResponseEntity.status(HttpStatus.CREATED).body(financeItemService.createItem(userId, request));
    }
}
