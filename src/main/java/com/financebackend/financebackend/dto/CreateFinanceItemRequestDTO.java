package com.financebackend.financebackend.dto;

import com.financebackend.financebackend.domain.financeitem.ItemType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Payload to create a finance item. When {@code installmentTotal} is greater than 1, one row is
 * created per installment (monthly), and {@code itemValue} is the value of EACH installment.
 * The owner is never part of the payload: it comes from the authenticated token.
 */
public record CreateFinanceItemRequestDTO(

        @NotNull ItemType itemType,
        UUID categoryId,
        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal itemValue,
        @Pattern(regexp = "^[A-Z]{3}$", message = "must be a 3-letter uppercase ISO code") String currency,
        @NotNull LocalDate dueDate,
        boolean paid,
        boolean fixed,
        @Min(1) @Max(360) Short installmentTotal,
        Map<String, Object> customProperties
) {
    public CreateFinanceItemRequestDTO {
        if (currency == null) currency = "BRL";
        if (installmentTotal == null) installmentTotal = 1;
        if (customProperties == null) customProperties = Map.of();
    }
}
