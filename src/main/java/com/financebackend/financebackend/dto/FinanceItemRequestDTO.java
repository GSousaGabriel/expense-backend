package com.financebackend.financebackend.dto;

import com.financebackend.financebackend.domain.financeitem.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FinanceItemRequestDTO(

        @NotBlank ItemType itemType,
        @NotNull boolean itemFixed,
        @NotNull boolean itemPaid,
        @NotBlank String itemInstallments,
        @NotBlank String itemCategory,
        @NotBlank String itemDate,
        @NotNull float itemValue
) {
}
