package com.financebackend.financebackend.persistence.mapper;

import com.financebackend.financebackend.domain.financeitem.FinanceItem;
import com.financebackend.financebackend.dto.UpdateFinanceItemRequestDTO;
import com.financebackend.financebackend.persistence.entity.FinanceItemEntity;
import org.springframework.stereotype.Component;

@Component
public class FinanceItemMapper {

    public FinanceItemEntity toEntity(FinanceItem item) {
        FinanceItemEntity e = new FinanceItemEntity();
        e.setId(item.id());
        e.setUserId(item.userId());
        e.setItemType(item.itemType());
        e.setCategoryId(item.categoryId());
        e.setItemValue(item.itemValue());
        e.setCurrency(item.currency());
        e.setDueDate(item.dueDate());
        e.setPaidAt(item.paidAt());
        e.setFixed(item.fixed());
        e.setInstallmentGroupId(item.installmentGroupId());
        e.setInstallmentNumber((short) item.installmentNumber());
        e.setInstallmentTotal((short) item.installmentTotal());
        e.setCustomProperties(item.customProperties());
        return e;
    }

    public void applyUpdate(FinanceItemEntity target, UpdateFinanceItemRequestDTO request) {
        target.setItemType(request.itemType());
        target.setCategoryId(request.categoryId());
        target.setItemValue(request.itemValue());
        target.setDueDate(request.dueDate());
        target.setFixed(request.fixed());
        target.setCustomProperties(request.customProperties());
    }

    public FinanceItem toDomain(FinanceItemEntity e) {
        return new FinanceItem(
                e.getId(), e.getUserId(), e.getItemType(), e.getCategoryId(), e.getItemValue(), e.getCurrency(),
                e.getDueDate(), e.getPaidAt(), e.isFixed(), e.getInstallmentGroupId(),
                e.getInstallmentNumber(), e.getInstallmentTotal(), e.getCustomProperties());
    }
}
