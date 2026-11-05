package com.financebackend.financebackend.service;

import com.financebackend.financebackend.domain.financeitem.FinanceItem;
import com.financebackend.financebackend.dto.FinanceItemRequestDTO;
import com.financebackend.financebackend.persistence.repository.FinanceItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.Instant;
import java.util.Date;

@Service
public class FinanceItemService {

    private final FinanceItemRepository financeItemRepository;

    public FinanceItemService(FinanceItemRepository financeItemRepository) {
        this.financeItemRepository = financeItemRepository;
    }

    @Transactional
    public FinanceItem createItem(@RequestBody FinanceItemRequestDTO financeItem) {

        Date date = Date.from(Instant.parse(financeItem.itemDate()));

        FinanceItem financeItemToCreate = new FinanceItem(
                financeItem.itemType().name(),
                financeItem.itemFixed(),
                financeItem.itemPaid(),
                financeItem.itemInstallments(),
                financeItem.itemCategory(),
                date,
                financeItem.itemValue()
        );

        return financeItemRepository.save(financeItemToCreate);
    }
}
