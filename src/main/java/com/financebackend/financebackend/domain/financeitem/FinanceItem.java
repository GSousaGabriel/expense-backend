package com.financebackend.financebackend.domain.financeitem;

import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document("FinanceItem")
@Getter
public class FinanceItem {

    @Id
    private String id;

    private final String itemType;
    private final boolean itemFixed;
    private final boolean itemPaid;
    private final String itemInstallments;
    private final String itemCategory;
    private final Date itemDate;
    private final float itemValue;

    public FinanceItem(String itemType, boolean itemFixed, boolean itemPaid, String itemInstallments, String itemCategory, Date itemDate, float itemValue) {
        super();
        this.itemType = itemType;
        this.itemFixed = itemFixed;
        this.itemPaid = itemPaid;
        this.itemInstallments = itemInstallments;
        this.itemCategory = itemCategory;
        this.itemDate = itemDate;
        this.itemValue = itemValue;
    }
}
