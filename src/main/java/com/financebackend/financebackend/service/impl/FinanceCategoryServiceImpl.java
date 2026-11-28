package com.financebackend.financebackend.service.impl;

import com.financebackend.financebackend.domain.financeitem.ItemType;
import com.financebackend.financebackend.dto.FinanceCategoryResponseDTO;
import com.financebackend.financebackend.persistence.entity.FinanceCategoryEntity;
import com.financebackend.financebackend.persistence.mapper.FinanceCategoryMapper;
import com.financebackend.financebackend.persistence.repository.FinanceCategoryRepository;
import com.financebackend.financebackend.service.FinanceCategoryService;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FinanceCategoryServiceImpl implements FinanceCategoryService {

    private final FinanceCategoryRepository financeCategoryRepository;
    private final FinanceCategoryMapper mapper;
    private final JdbcClient jdbc;

    public FinanceCategoryServiceImpl(FinanceCategoryRepository financeCategoryRepository, FinanceCategoryMapper mapper, JdbcClient jdbc) {
        this.financeCategoryRepository = financeCategoryRepository;
        this.mapper = mapper;
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public List<FinanceCategoryResponseDTO> getAllAvailableCategories(UUID userId) {
        bindUserForRowLevelSecurity(userId);
//        if (request.categoryId() != null) {
//            requireOwned("category", request.categoryId(), userId, "categoryId");
//        }

        boolean isFirstAccess = this.isFirstAccess(userId);

        if (isFirstAccess) {
            createInitialCategories(userId);
        }

        List<FinanceCategoryEntity> categories = financeCategoryRepository.findAllByUserIdAndDeletedAtIsNull(userId);

        return categories.stream().map(mapper::toResponse).toList();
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

    private boolean isFirstAccess(UUID userId) {
        return !financeCategoryRepository.existsByUserId(userId);
    }

    private void createInitialCategories(UUID userId) {
        List<FinanceCategoryEntity> initialCategoriesEntities = new ArrayList<>();
        List<String> initialExpenses = List.of("Clothing", "Education", "Electronics", "Health", "Recreation", "Restaurant", "Services", "Supermarket", "Transport", "Travel");
        List<String> initialIncomes = List.of("Gift", "Investment", "Rewards", "Salary");

        initialCategoriesEntities.addAll(initialExpenses
                .stream()
                .map(expense -> mapper.toEntity(userId, expense, ItemType.EXPENSE)).toList());
        initialCategoriesEntities.addAll(initialIncomes
                .stream()
                .map(expense -> mapper.toEntity(userId, expense, ItemType.INCOME)).toList());

        financeCategoryRepository.saveAll(initialCategoriesEntities);
    }
}
