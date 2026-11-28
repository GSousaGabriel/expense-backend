package com.financebackend.financebackend.persistence.mapper;

import com.financebackend.financebackend.domain.financeCategory.FinanceCategory;
import com.financebackend.financebackend.domain.financeitem.ItemType;
import com.financebackend.financebackend.dto.FinanceCategoryResponseDTO;
import com.financebackend.financebackend.persistence.entity.FinanceCategoryEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FinanceCategoryMapper {

    public FinanceCategoryEntity toEntity(UUID userId, String name, ItemType itemType) {
        FinanceCategoryEntity e = new FinanceCategoryEntity();
        e.setUserId(userId);
        e.setName(name);
        e.setItemType(itemType);
        return e;
    }

    public FinanceCategory toDomain(FinanceCategoryEntity e) {
        return new FinanceCategory(e.getId(), e.getUserId(), e.getName(), e.getCreatedAt(), e.getDeletedAt(), e.getItemType());
    }

    public FinanceCategoryResponseDTO toResponse(FinanceCategoryEntity e) {
        return new FinanceCategoryResponseDTO(e.getId(), e.getName(), e.getItemType());
    }
}
