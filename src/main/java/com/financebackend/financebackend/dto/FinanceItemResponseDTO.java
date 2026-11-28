package com.financebackend.financebackend.dto;

import com.financebackend.financebackend.domain.financeitem.FinanceItem;
import com.financebackend.financebackend.domain.financeitem.ItemType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public record FinanceItemResponseDTO(
        UUID id,
        ItemType itemType,
        UUID categoryId,
        BigDecimal amount,
        String currency,
        LocalDate dueDate,
        Instant paidAt,
        boolean fixed,
        UUID installmentGroupId,
        int installmentNumber,
        int installmentTotal,
        Map<String, Object> customProperties
) {
    public static FinanceItemResponseDTO from(FinanceItem e) {
        return new FinanceItemResponseDTO(
                e.id(), e.itemType(), e.categoryId(), e.amount(), e.currency(),
                e.dueDate(), e.paidAt(), e.fixed(), e.installmentGroupId(),
                e.installmentNumber(), e.installmentTotal(), e.customProperties());
    }
}
