package com.financebackend.financebackend.service;

import com.financebackend.financebackend.dto.CreateFinanceItemRequestDTO;
import com.financebackend.financebackend.dto.FinanceItemResponseDTO;
import com.financebackend.financebackend.dto.UpdateFinanceItemRequestDTO;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface FinanceItemService {

    List<FinanceItemResponseDTO> findAllByMonth(UUID userId, YearMonth period);

    /**
     * Creates a new item (one row per installment) owned by the given Keycloak user id (token "sub").
     *
     * @return the first installment, which is the item the user created
     */
    FinanceItemResponseDTO createItem(UUID userId, CreateFinanceItemRequestDTO request);

    /**
     * Replaces the editable fields of an existing item owned by the user.
     *
     * @throws org.springframework.web.server.ResponseStatusException 404 if the item does not exist for this user
     */
    FinanceItemResponseDTO updateItem(UUID userId, UUID itemId, UpdateFinanceItemRequestDTO request);

    void deleteItem(UUID userId, UUID itemId);
}
