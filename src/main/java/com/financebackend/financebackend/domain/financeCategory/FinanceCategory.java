package com.financebackend.financebackend.domain.financeCategory;

import com.financebackend.financebackend.domain.financeitem.ItemType;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain model of a category. Framework-free. {@code id} is null until persisted.
 */
public record FinanceCategory(UUID id, UUID userId, String name, Instant createdAt, Instant deletedAt,
                              ItemType itemType) {

}
