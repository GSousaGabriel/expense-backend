package com.financebackend.financebackend.controller;

import com.financebackend.financebackend.domain.financeitem.FinanceItem;
import com.financebackend.financebackend.dto.FinanceItemRequestDTO;
import com.financebackend.financebackend.service.FinanceItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items")
public class FinanceItemController {

    private final FinanceItemService financeItemService;

    public FinanceItemController(FinanceItemService financeItemService) {
        this.financeItemService = financeItemService;
    }

    @PostMapping
    public ResponseEntity<FinanceItem> createItem(@RequestBody @Valid FinanceItemRequestDTO financeItem) {
        FinanceItem createdItem = financeItemService.createItem(financeItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }
}
