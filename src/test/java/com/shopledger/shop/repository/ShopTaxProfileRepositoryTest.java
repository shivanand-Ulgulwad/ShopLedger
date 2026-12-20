
package com.shopledger.shop.repository;

import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.entity.ShopTaxProfileEntity;
import com.shopledger.testsupport.AbstractMySqlIntegrationTest;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class ShopTaxProfileRepositoryTest extends AbstractMySqlIntegrationTest {

    @Autowired
    private ShopTaxProfileRepository shopTaxProfileRepository;

    @Autowired
    private EntityManager entityManager;

    private ShopEntity shop;

    @BeforeEach
    void setUp() {

        shop = new ShopEntity();

        shop.setShopCode("TEST-SHOP-001");
        shop.setName("Test Electronics Store");
        shop.setPhone("9876543210");
        shop.setAddress("Test Address");
        shop.setActive(true);

        entityManager.persist(shop);
        entityManager.flush();
        entityManager.clear();
    }


    @Test
    void shouldSaveShopTaxProfile() {

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();

        taxProfile.setShop(shop);
        taxProfile.setGstin("27ABCDE1234F1Z5");
        taxProfile.setStateCode("27");
        taxProfile.setStateName("Maharashtra");
        taxProfile.setRegistered(true);

        ShopTaxProfileEntity saved =
                shopTaxProfileRepository.saveAndFlush(taxProfile);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getGstin()).isEqualTo("27ABCDE1234F1Z5");
        assertThat(saved.getStateCode()).isEqualTo("27");
        assertThat(saved.getStateName()).isEqualTo("Maharashtra");
        assertThat(saved.isRegistered()).isTrue();
        assertThat(saved.getShop().getId()).isEqualTo(shop.getId());
    }


    @Test
    void shouldFindTaxProfileByShopId() {

        ShopTaxProfileEntity taxProfile = new ShopTaxProfileEntity();

        taxProfile.setShop(shop);
        taxProfile.setGstin("27ABCDE1234F1Z5");
        taxProfile.setStateCode("27");
        taxProfile.setStateName("Maharashtra");
        taxProfile.setRegistered(true);

        shopTaxProfileRepository.saveAndFlush(taxProfile);

        Optional<ShopTaxProfileEntity> result =
                shopTaxProfileRepository.findByShop_Id(shop.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getGstin()).isEqualTo("27ABCDE1234F1Z5");
        assertThat(result.get().getStateCode()).isEqualTo("27");
        assertThat(result.get().getStateName()).isEqualTo("Maharashtra");
    }


    @Test
    void shouldReturnEmptyWhenShopHasNoTaxProfile() {

        Optional<ShopTaxProfileEntity> result =
                shopTaxProfileRepository.findByShop_Id(shop.getId());

        assertThat(result).isEmpty();
    }


    @Test
    void shouldNotAllowDuplicateTaxProfilesForSameShop() {

        ShopTaxProfileEntity firstProfile = new ShopTaxProfileEntity();

        firstProfile.setShop(shop);
        firstProfile.setGstin("27ABCDE1234F1Z5");
        firstProfile.setStateCode("27");
        firstProfile.setStateName("Maharashtra");
        firstProfile.setRegistered(true);

        shopTaxProfileRepository.saveAndFlush(firstProfile);

        ShopTaxProfileEntity secondProfile = new ShopTaxProfileEntity();

        secondProfile.setShop(shop);
        secondProfile.setGstin("27XYZAB5678C1Z2");
        secondProfile.setStateCode("27");
        secondProfile.setStateName("Maharashtra");
        secondProfile.setRegistered(true);

        assertThatThrownBy(() ->
                shopTaxProfileRepository.saveAndFlush(secondProfile)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }



}

