package com.financebackend.financebackend.service.impl;

import com.financebackend.financebackend.domain.financeitem.FinanceItem;
import com.financebackend.financebackend.dto.CreateFinanceItemRequestDTO;
import com.financebackend.financebackend.dto.FinanceItemResponseDTO;
import com.financebackend.financebackend.dto.UpdateFinanceItemRequestDTO;
import com.financebackend.financebackend.persistence.entity.FinanceItemEntity;
import com.financebackend.financebackend.persistence.mapper.FinanceItemMapper;
import com.financebackend.financebackend.persistence.repository.FinanceItemRepository;
import com.financebackend.financebackend.service.FinanceItemService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
public class FinanceItemServiceImpl implements FinanceItemService {

    private final FinanceItemRepository financeItemRepository;
    private final FinanceItemMapper mapper;
    private final JdbcClient jdbc;

    public FinanceItemServiceImpl(FinanceItemRepository financeItemRepository, FinanceItemMapper mapper, JdbcClient jdbc) {
        this.financeItemRepository = financeItemRepository;
        this.mapper = mapper;
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public List<FinanceItemResponseDTO> findAllByMonth(UUID userId, YearMonth period) {
        bindUserForRowLevelSecurity(userId);
        return financeItemRepository
                .findAllByUserIdAndPeriod(userId, period.getMonthValue(), period.getYear())
                .stream()
                .map(mapper::toDomain)
                .map(FinanceItemResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public FinanceItemResponseDTO createItem(UUID userId, CreateFinanceItemRequestDTO request) {
        bindUserForRowLevelSecurity(userId);
        requireOwnedCategoryIfPresent(request.categoryId(), userId);

        List<FinanceItem> items = FinanceItem.createInstallments(
                userId, request.itemType(), request.categoryId(), request.itemValue(), request.currency(),
                request.dueDate(), request.paid(), request.fixed(), request.installmentTotal(),
                request.customProperties());

        List<FinanceItemEntity> saved = financeItemRepository.saveAll(items.stream().map(mapper::toEntity).toList());

        return FinanceItemResponseDTO.from(mapper.toDomain(saved.getFirst()));
    }

    @Override
    @Transactional
    public FinanceItemResponseDTO updateItem(UUID userId, UUID itemId, UpdateFinanceItemRequestDTO request) {
        bindUserForRowLevelSecurity(userId);

        FinanceItemEntity item = financeItemRepository.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
        requireOwnedCategoryIfPresent(request.categoryId(), userId);

        mapper.applyUpdate(item, request);
        item.setPaidAt(resolvePaidAt(request.paid(), item.getPaidAt()));

        return FinanceItemResponseDTO.from(mapper.toDomain(item));
    }

    @Override
    @Transactional
    public void deleteItem(UUID userId, UUID itemId) {
        bindUserForRowLevelSecurity(userId);
        FinanceItemEntity item = financeItemRepository.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
        financeItemRepository.delete(item);
    }

    private Instant resolvePaidAt(boolean paid, Instant currentPaidAt) {
        if (!paid) {
            return null;
        }
        return currentPaidAt != null ? currentPaidAt : Instant.now();
    }

    private void requireOwnedCategoryIfPresent(UUID categoryId, UUID userId) {
        if (categoryId != null) {
            requireOwned("category", categoryId, userId, "categoryId");
        }
    }

    /**
     * Feeds the Postgres RLS policies (current_setting('app.user_id')); is_local=true scopes it to this transaction.
     */
    private void bindUserForRowLevelSecurity(UUID userId) {
        jdbc.sql("select set_config('app.user_id', :userId, true)")
                .param("userId", userId.toString())
                .query()
                .singleRow();
    }

    /**
     * FK checks bypass RLS, so without this a user could attach another user's category id.
     * Table names are internal constants, never user input.
     */
    private void requireOwned(String table, UUID id, UUID userId, String field) {
        boolean owned = jdbc.sql("select exists(select 1 from " + table
                        + " where id = :id and user_id = :userId and deleted_at is null)")
                .param("id", id)
                .param("userId", userId)
                .query(Boolean.class)
                .single();
        if (!owned) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown " + field);
        }
    }
}
