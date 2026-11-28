package com.financebackend.financebackend.controller;

import com.financebackend.financebackend.dto.FinanceCategoryResponseDTO;
import com.financebackend.financebackend.service.FinanceCategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
public class FinanceCategoryController {

    private final FinanceCategoryService financeCategoryService;

    public FinanceCategoryController(FinanceCategoryService financeCategoryService) {
        this.financeCategoryService = financeCategoryService;
    }

    @GetMapping
    public ResponseEntity<List<FinanceCategoryResponseDTO>> getAllAvailableCategories(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");//UUID.fromString(jwt.getSubject()); // Keycloak user id
        return ResponseEntity.status(HttpStatus.OK).body(financeCategoryService.getAllAvailableCategories(userId));
    }
}
