package com.financebackend.financebackend.dto;

import com.financebackend.financebackend.domain.financeitem.ItemType;

import java.util.UUID;

public record FinanceCategoryResponseDTO(
        UUID id,
        String name,
        ItemType itemType
) {
}
