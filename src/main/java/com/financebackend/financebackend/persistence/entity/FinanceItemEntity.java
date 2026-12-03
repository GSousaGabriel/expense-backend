package com.financebackend.financebackend.persistence.entity;

import com.financebackend.financebackend.domain.financeitem.ItemType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "finance_item")
@Getter
@Setter
@NoArgsConstructor
public class FinanceItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 10)
    private ItemType itemType;

    @Column(name = "category_id")
    private UUID categoryId;

    @Column(name = "item_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal itemValue;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "is_fixed", nullable = false)
    private boolean fixed;

    @Column(name = "installment_group_id")
    private UUID installmentGroupId;

    @Column(name = "installment_number", nullable = false)
    private short installmentNumber;

    @Column(name = "installment_total", nullable = false)
    private short installmentTotal;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_properties", nullable = false)
    private Map<String, Object> customProperties;

    // Filled by DB defaults / trigger; never written from Java.
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;
}
