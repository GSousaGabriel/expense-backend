package com.financebackend.financebackend.service;

import com.financebackend.financebackend.dto.FinanceItemRequestDTO;
import com.financebackend.financebackend.dto.FinanceItemResponseDTO;

import java.util.List;
import java.util.UUID;

public interface FinanceItemService {

    /**
     * Creates the item (one row per installment) for the given Keycloak user id (token "sub").
     */
    List<FinanceItemResponseDTO> createItem(UUID userId, FinanceItemRequestDTO request);
}
