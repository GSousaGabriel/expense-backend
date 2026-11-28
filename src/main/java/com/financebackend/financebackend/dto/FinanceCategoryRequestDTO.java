package com.financebackend.financebackend.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Payload to create a finance item. When {@code installments} is greater than 1, one row is
 * created per installment (monthly), and {@code amount} is the value of EACH installment.
 * The owner is never part of the payload: it comes from the authenticated token.
 */
public record FinanceCategoryRequestDTO(

        @NotNull String name
) {
}
