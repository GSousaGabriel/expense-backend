package com.financebackend.financebackend.service;

import com.financebackend.financebackend.persistence.entity.FinanceItemTypeEntity;

import java.util.List;

public interface FinanceItemTypeService {

    List<FinanceItemTypeEntity> getAllItemTypes();
}
