package com.financebackend.financebackend.controller;

import com.financebackend.financebackend.persistence.entity.FinanceItemTypeEntity;
import com.financebackend.financebackend.service.FinanceItemTypeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/itemType")
public class FinanceItemTypeController {

    private final FinanceItemTypeService financeItemTypeService;

    public FinanceItemTypeController(FinanceItemTypeService financeItemTypeService) {
        this.financeItemTypeService = financeItemTypeService;
    }

    @GetMapping
    public ResponseEntity<List<FinanceItemTypeEntity>> getAllAvailableTypes() {
        return ResponseEntity.status(HttpStatus.OK).body(financeItemTypeService.getAllItemTypes());
    }
}
