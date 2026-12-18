package com.shopledger.shop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "shop_tax_profiles",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_shop_tax_profiles_shop",
                        columnNames = "shop_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ShopTaxProfileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "shop_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_shop_tax_profiles_shop")
    )
    private ShopEntity shop;

    @Column(length = 15)
    private String gstin;

    @Column(name = "state_code", nullable = false, length = 2)
    private String stateCode;

    @Column(name = "state_name", nullable = false, length = 100)
    private String stateName;

    @Column(nullable = false)
    private boolean registered = false;
}
