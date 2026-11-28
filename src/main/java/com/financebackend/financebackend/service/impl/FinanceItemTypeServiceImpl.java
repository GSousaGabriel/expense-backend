package com.financebackend.financebackend.service.impl;

import com.financebackend.financebackend.persistence.entity.FinanceItemTypeEntity;
import com.financebackend.financebackend.persistence.repository.FinanceItemTypeRepository;
import com.financebackend.financebackend.service.FinanceItemTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FinanceItemTypeServiceImpl implements FinanceItemTypeService {

    private final FinanceItemTypeRepository repository;

    public FinanceItemTypeServiceImpl(FinanceItemTypeRepository repository) {
        this.repository = repository;
    }

    public List<FinanceItemTypeEntity> getAllItemTypes() {
        return this.repository.findAll();
    }
}
