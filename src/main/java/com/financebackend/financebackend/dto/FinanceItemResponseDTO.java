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
        BigDecimal itemValue,
        String currency,
        LocalDate dueDate,
        boolean paid,
        boolean fixed,
        int installmentNumber,
        int installmentTotal,
        Map<String, Object> customProperties
) {
    public static FinanceItemResponseDTO from(FinanceItem e) {
        boolean isPaid = e.paidAt() != null;

        return new FinanceItemResponseDTO(
                e.id(), e.itemType(), e.categoryId(), e.itemValue(), e.currency(),
                e.dueDate(), isPaid, e.fixed(),
                e.installmentNumber(), e.installmentTotal(), e.customProperties());
    }
}
