package com.financebackend.financebackend.domain.financeitem;

import jakarta.annotation.Nullable;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Domain model of a finance item. Framework-free: no JPA, Spring or Jackson.
 * {@code id} is null until the item is persisted. Build new items with {@link #createInstallments};
 */
public record FinanceItem(UUID id, UUID userId, ItemType itemType, UUID categoryId, BigDecimal itemValue, String currency,
                          LocalDate dueDate, @Nullable Instant paidAt, boolean fixed, UUID installmentGroupId,
                          int installmentNumber, int installmentTotal, Map<String, Object> customProperties) {

    /**
     * Builds one item per installment (monthly). {@code itemValue} is the value of EACH installment;
     * only the first installment can be created already paid.
     */
    public static List<FinanceItem> createInstallments(
            UUID userId, ItemType itemType, UUID categoryId, BigDecimal itemValue, String currency,
            LocalDate firstDueDate, boolean paid, boolean fixed, int installments,
            Map<String, Object> customProperties) {

        if (installments < 1) {
            throw new IllegalArgumentException("installments must be >= 1");
        }
        UUID groupId = installments > 1 ? UUID.randomUUID() : null;
        List<FinanceItem> items = new ArrayList<>(installments);
        for (int n = 1; n <= installments; n++) {
            items.add(new FinanceItem(
                    null, userId, itemType, categoryId, itemValue, currency,
                    // plusMonths on the original date (not cumulative) keeps day-of-month stable (31st -> 28th -> 31st)
                    firstDueDate.plusMonths(n - 1L),
                    n == 1 && paid ? Instant.now() : null,
                    fixed, groupId, n, installments, customProperties));
        }
        return items;
    }
}
