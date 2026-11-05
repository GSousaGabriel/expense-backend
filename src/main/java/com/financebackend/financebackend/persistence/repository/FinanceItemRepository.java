package com.financebackend.financebackend.persistence.repository;

import com.financebackend.financebackend.domain.financeitem.FinanceItem;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface FinanceItemRepository extends MongoRepository<FinanceItem, String> {

    @Query("{name: '?0'}")
    List<FinanceItem> findItemByCategory(String category);

    FinanceItem findItemById(String id);
}
