package com.financebackend.financebackend.persistence.entity;


import com.financebackend.financebackend.domain.financeitem.ItemType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "item_type")
@Getter
@NoArgsConstructor
public class FinanceItemTypeEntity {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "name", length = 10)
    private ItemType name;
}
