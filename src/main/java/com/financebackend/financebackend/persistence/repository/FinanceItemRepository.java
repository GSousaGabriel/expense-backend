package com.financebackend.financebackend.persistence.repository;

import com.financebackend.financebackend.persistence.entity.FinanceItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FinanceItemRepository extends JpaRepository<FinanceItemEntity, UUID> {

    Optional<FinanceItemEntity> findByIdAndUserIdAndDeletedAtIsNull(UUID id, UUID userId);
}
