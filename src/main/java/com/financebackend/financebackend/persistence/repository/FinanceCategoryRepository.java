package com.financebackend.financebackend.persistence.repository;

import com.financebackend.financebackend.persistence.entity.FinanceCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FinanceCategoryRepository extends JpaRepository<FinanceCategoryEntity, UUID> {

    List<FinanceCategoryEntity> findAllByUserIdAndDeletedAtIsNull(UUID userId);

    /**
     * Counts soft-deleted rows too, so deleting every category never re-triggers the default seed.
     */
    boolean existsByUserId(UUID userId);
}
