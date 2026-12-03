package com.financebackend.financebackend.dto;

import com.financebackend.financebackend.domain.financeitem.ItemType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Full replacement (PUT) of the editable fields of ONE existing item; the id comes from the URL.
 * Installment structure (number/total/group) is not editable here.
 */
public record UpdateFinanceItemRequestDTO(

        @NotNull ItemType itemType,
        UUID categoryId,
        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal itemValue,
        @NotNull @Pattern(regexp = "^[A-Z]{3}$", message = "must be a 3-letter uppercase ISO code") String currency,
        @NotNull LocalDate dueDate,
        boolean paid,
        boolean fixed,
        Map<String, Object> customProperties
) {
    public UpdateFinanceItemRequestDTO {
        if (customProperties == null) customProperties = Map.of();
    }
}
