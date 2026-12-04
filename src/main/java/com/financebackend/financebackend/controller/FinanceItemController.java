package com.financebackend.financebackend.controller;

import com.financebackend.financebackend.dto.CreateFinanceItemRequestDTO;
import com.financebackend.financebackend.dto.FinanceItemResponseDTO;
import com.financebackend.financebackend.dto.UpdateFinanceItemRequestDTO;
import com.financebackend.financebackend.service.FinanceItemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/items")
public class FinanceItemController {

    private final FinanceItemService financeItemService;

    public FinanceItemController(FinanceItemService financeItemService) {
        this.financeItemService = financeItemService;
    }

    @GetMapping
    public ResponseEntity<List<FinanceItemResponseDTO>> findAll(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("period") YearMonth period
    ){
        UUID currentUser = currentUserId(jwt);
        return ResponseEntity.ok(financeItemService.findAllByMonth(currentUser, period));
    }

    @PostMapping
    public ResponseEntity<FinanceItemResponseDTO> createItem(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid CreateFinanceItemRequestDTO request) {
        FinanceItemResponseDTO created = financeItemService.createItem(currentUserId(jwt), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinanceItemResponseDTO> updateItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestBody @Valid UpdateFinanceItemRequestDTO request) {
        return ResponseEntity.ok(financeItemService.updateItem(currentUserId(jwt), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ){
        financeItemService.deleteItem(currentUserId(jwt), id);
        return ResponseEntity.ok().build();
    }

    /** Keycloak user id ("sub" claim). */
    private UUID currentUserId(Jwt jwt) {
        return UUID.fromString("550e8400-e29b-41d4-a716-446655440000"); // TODO: UUID.fromString(jwt.getSubject())
    }
}
