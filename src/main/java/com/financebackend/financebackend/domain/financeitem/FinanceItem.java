package com.financebackend.financebackend.domain.financeitem;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Domain model of a finance item. Framework-free: no JPA, Spring or Jackson.
 * {@code id} is null until the item is persisted. Build new items with {@link #createInstallments};
 */
public record FinanceItem(UUID id, UUID userId, ItemType itemType, UUID categoryId, BigDecimal amount, String currency,
                          LocalDate dueDate, Instant paidAt, boolean fixed, UUID installmentGroupId,
                          int installmentNumber, int installmentTotal, Map<String, Object> customProperties) {

    /**
     * Builds one item per installment (monthly). {@code amount} is the value of EACH installment;
     * only the first installment can be created already paid.
     */
    public static List<FinanceItem> createInstallments(
            UUID userId, ItemType itemType, UUID categoryId, BigDecimal amount, String currency,
            LocalDate firstDueDate, Instant paidAt, boolean fixed, int installments,
            Map<String, Object> customProperties) {

        if (installments < 1) {
            throw new IllegalArgumentException("installments must be >= 1");
        }
        UUID groupId = installments > 1 ? UUID.randomUUID() : null;
        List<FinanceItem> items = new ArrayList<>(installments);
        for (int n = 1; n <= installments; n++) {
            items.add(new FinanceItem(
                    null, userId, itemType, categoryId, amount, currency,
                    // plusMonths on the original date (not cumulative) keeps day-of-month stable (31st -> 28th -> 31st)
                    firstDueDate.plusMonths(n - 1L),
                    n == 1 ? paidAt : null,
                    fixed, groupId, n, installments, customProperties));
        }
        return items;
    }
}
