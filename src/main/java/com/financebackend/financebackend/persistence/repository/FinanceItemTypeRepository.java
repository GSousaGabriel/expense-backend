package com.financebackend.financebackend.persistence.repository;

import com.financebackend.financebackend.persistence.entity.FinanceItemTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinanceItemTypeRepository extends JpaRepository<FinanceItemTypeEntity, String> {
}
