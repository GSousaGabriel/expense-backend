package com.financebackend.financebackend.persistence.mapper;

import com.financebackend.financebackend.domain.financeitem.FinanceItem;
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
        e.setAmount(item.amount());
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

    public FinanceItem toDomain(FinanceItemEntity e) {
        return new FinanceItem(
                e.getId(), e.getUserId(), e.getItemType(), e.getCategoryId(), e.getAmount(), e.getCurrency(),
                e.getDueDate(), e.getPaidAt(), e.isFixed(), e.getInstallmentGroupId(),
                e.getInstallmentNumber(), e.getInstallmentTotal(), e.getCustomProperties());
    }
}
