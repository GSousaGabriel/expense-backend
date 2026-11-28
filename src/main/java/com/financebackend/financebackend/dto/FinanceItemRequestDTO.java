package com.financebackend.financebackend.dto;

import com.financebackend.financebackend.domain.financeitem.ItemType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Payload to create a finance item. When {@code installments} is greater than 1, one row is
 * created per installment (monthly), and {@code amount} is the value of EACH installment.
 * The owner is never part of the payload: it comes from the authenticated token.
 */
public record FinanceItemRequestDTO(

        @NotNull ItemType itemType,
        UUID categoryId,
        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal amount,
        @Pattern(regexp = "^[A-Z]{3}$", message = "must be a 3-letter uppercase ISO code") String currency,
        @NotNull LocalDate dueDate,
        Instant paidAt,
        boolean fixed,
        @Min(1) @Max(360) Integer installments,
        Map<String, Object> customProperties
) {
    public FinanceItemRequestDTO {
        if (currency == null) currency = "BRL";
        if (installments == null) installments = 1;
        if (customProperties == null) customProperties = Map.of();
    }
}
