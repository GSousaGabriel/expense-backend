package com.financebackend.financebackend.persistence.repository;

import com.financebackend.financebackend.persistence.entity.FinanceItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FinanceItemRepository extends JpaRepository<FinanceItemEntity, UUID> {

    @Query("""
            SELECT item FROM FinanceItemEntity item
            WHERE item.userId = :userId
              AND MONTH(item.dueDate) = :month
              AND YEAR(item.dueDate) = :year
            ORDER BY item.dueDate
            """)
    List<FinanceItemEntity> findAllByUserIdAndPeriod(
            @Param("userId") UUID userId,
            @Param("month")int month,
            @Param("year") int year);

    Optional<FinanceItemEntity> findByIdAndUserId(UUID id, UUID userId);
}
