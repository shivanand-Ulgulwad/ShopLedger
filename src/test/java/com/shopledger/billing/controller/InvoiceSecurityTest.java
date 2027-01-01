
package com.shopledger.billing.controller;

import com.shopledger.auth.service.JwtService;
import com.shopledger.billing.service.BillingService;
import com.shopledger.common.config.JwtProperties;
import com.shopledger.common.config.SecurityConfig;
import com.shopledger.common.exception.GlobalExceptionHandler;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.user.entity.UserEntity;
import com.shopledger.user.enums.UserRole;
import com.shopledger.user.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InvoiceController.class)
@Import({
        SecurityConfig.class,
        GlobalExceptionHandler.class,
        JwtService.class,
        JwtProperties.class
})
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.jwt.secret=VGhpc0lzQVNob3BMZWRnZXJUZXN0U2VjcmV0S2V5Rm9ySFMyNTY=",
        "app.jwt.access-token-expiration-minutes=15"
})
class InvoiceSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BillingService billingService;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void shouldReturn401WhenAccessingInvoiceWithoutToken() throws Exception {

        mockMvc.perform(get("/api/v1/invoices/500"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(billingService);
    }


    @Test
    void shouldReturn401WhenAccessingInvoiceWithInvalidToken() throws Exception {

        mockMvc.perform(get("/api/v1/invoices/500")
                        .header(
                                "Authorization",
                                "Bearer invalid.jwt.token"
                        ))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userRepository);
        verifyNoInteractions(billingService);
    }

    @Test
    void shouldAllowAccessWhenValidTokenIsProvided() throws Exception {

        // Arrange: create an active shop
        ShopEntity shop = new ShopEntity();
        shop.setId(1L);
        shop.setShopCode("SHOP001");
        shop.setName("Test Shop");
        shop.setActive(true);

        // Arrange: create an active shop owner
        UserEntity user = new UserEntity();
        user.setId(100L);
        user.setShop(shop);
        user.setFullName("Test Owner");
        user.setEmail("owner@test.com");
        user.setPasswordHash("not-used");
        user.setRole(UserRole.OWNER);
        user.setActive(true);

        when(userRepository.findWithShopById(100L))
                .thenReturn(Optional.of(user));

        // Generate a genuine signed JWT
        String token = jwtService.generateAccessToken(user);

        // Act and Assert
        mockMvc.perform(get("/api/v1/invoices/500")
                        .header(
                                "Authorization",
                                "Bearer " + token
                        ))
                .andExpect(status().isOk());

        verify(userRepository).findWithShopById(100L);
        verify(billingService).getInvoice(500L);
    }

    @Test
    void shouldReturn401WhenUserIsInactive() throws Exception {
        // Arrange: create an active shop
        ShopEntity shop = new ShopEntity();
        shop.setId(1L);
        shop.setShopCode("SHOP001");
        shop.setName("Test Shop");
        shop.setActive(true);

        // Create an inactive user
        UserEntity user = new UserEntity();
        user.setId(100L);
        user.setShop(shop);
        user.setFullName("Inactive Owner");
        user.setEmail("inactive@test.com");
        user.setPasswordHash("not-used");
        user.setRole(UserRole.OWNER);
        user.setActive(false);

        // The database lookup returns this inactive user
        when(userRepository.findWithShopById(100L))
                .thenReturn(Optional.of(user));

        // Generate a valid JWT for the user
        String token = jwtService.generateAccessToken(user);

        // Act & Assert
        mockMvc.perform(get("/api/v1/invoices/500")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());

        // Verify authentication lookup happened, but billing was not accessed
        verify(userRepository).findWithShopById(100L);
        verifyNoInteractions(billingService);
    }

    @Test
    void shouldReturn401WhenShopIsInactive() throws Exception {
        ShopEntity shop = new ShopEntity();
        shop.setId(1L);
        shop.setShopCode("SHOP001");
        shop.setName("Inactive Shop");
        shop.setActive(false);

        UserEntity user = new UserEntity();
        user.setId(100L);
        user.setShop(shop);
        user.setFullName("Test Owner");
        user.setEmail("owner@test.com");
        user.setPasswordHash("not-used");
        user.setRole(UserRole.OWNER);
        user.setActive(true);

        when(userRepository.findWithShopById(100L))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateAccessToken(user);

        mockMvc.perform(get("/api/v1/invoices/500")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());

        verify(userRepository).findWithShopById(100L);
        verifyNoInteractions(billingService);
    }

    @Test
    void shouldReturn401WhenJwtShopCodeDoesNotMatchDatabase() throws Exception {
        ShopEntity shop = new ShopEntity();
        shop.setId(1L);
        shop.setShopCode("SHOP001");
        shop.setName("Test Shop");
        shop.setActive(true);

        UserEntity user = new UserEntity();
        user.setId(100L);
        user.setShop(shop);
        user.setFullName("Test Owner");
        user.setEmail("owner@test.com");
        user.setPasswordHash("not-used");
        user.setRole(UserRole.OWNER);
        user.setActive(true);

        when(userRepository.findWithShopById(100L))
                .thenReturn(Optional.of(user));

        // Generate token while the shop code is SHOP001.
        String token = jwtService.generateAccessToken(user);

        // Simulate the database shop code changing after token issuance.
        shop.setShopCode("SHOP999");

        mockMvc.perform(get("/api/v1/invoices/500")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());

        verify(userRepository).findWithShopById(100L);
        verifyNoInteractions(billingService);
    }


}
