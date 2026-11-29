
package com.shopledger.shop.entity;

import com.shopledger.user.entity.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "shops",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_shops_shop_code",
                        columnNames = "shop_code"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ShopEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shop_code", nullable = false, length = 30)
    private String shopCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 20)
    private String phone;

    @Column(length = 255)
    private String address;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "shop", fetch = FetchType.LAZY)
    private List<UserEntity> users = new ArrayList<>();
}
