
package com.shopledger.shop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopledger.auth.service.JwtService;
import com.shopledger.common.config.SecurityConfig;
import com.shopledger.common.exception.GlobalExceptionHandler;
import com.shopledger.shop.dto.ShopTaxProfileRequest;
import com.shopledger.shop.dto.ShopTaxProfileResponse;
import com.shopledger.shop.service.ShopTaxProfileService;
import com.shopledger.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ShopTaxProfileController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class ShopTaxProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ShopTaxProfileService shopTaxProfileService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    @WithMockUser(roles = "OWNER")
    void createTaxProfile_shouldReturnCreated_whenRequestIsValid()
            throws Exception {

        // Arrange
        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("27");
        request.setStateName("Maharashtra");
        request.setRegistered(true);

        ShopTaxProfileResponse response = new ShopTaxProfileResponse(
                500L,
                "27ABCDE1234F1Z5",
                "27",
                "Maharashtra",
                true
        );

        when(shopTaxProfileService.createTaxProfile(
                any(ShopTaxProfileRequest.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/v1/shop/tax-profile")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(500))
                .andExpect(jsonPath("$.gstin").value("27ABCDE1234F1Z5"))
                .andExpect(jsonPath("$.stateCode").value("27"))
                .andExpect(jsonPath("$.stateName").value("Maharashtra"))
                .andExpect(jsonPath("$.registered").value(true));

        verify(shopTaxProfileService)
                .createTaxProfile(any(ShopTaxProfileRequest.class));
    }

    @Test
    @WithMockUser(roles = "OWNER")
    void getTaxProfile_shouldReturnOk_whenProfileExists()
            throws Exception {

        ShopTaxProfileResponse response = new ShopTaxProfileResponse(
                500L,
                "27ABCDE1234F1Z5",
                "27",
                "Maharashtra",
                true
        );

        when(shopTaxProfileService.getTaxProfile()).thenReturn(response);

        mockMvc.perform(get("/api/v1/shop/tax-profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(500))
                .andExpect(jsonPath("$.gstin").value("27ABCDE1234F1Z5"))
                .andExpect(jsonPath("$.stateCode").value("27"))
                .andExpect(jsonPath("$.stateName").value("Maharashtra"))
                .andExpect(jsonPath("$.registered").value(true));

        verify(shopTaxProfileService).getTaxProfile();
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void updateTaxProfile_shouldReturnOk_whenRequestIsValid()
            throws Exception {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("29ABCDE1234F1Z5");
        request.setStateCode("29");
        request.setStateName("Karnataka");
        request.setRegistered(true);

        ShopTaxProfileResponse response = new ShopTaxProfileResponse(
                500L, "29ABCDE1234F1Z5", "29", "Karnataka", true
        );

        when(shopTaxProfileService.updateTaxProfile(
                any(ShopTaxProfileRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/shop/tax-profile")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(500))
                .andExpect(jsonPath("$.gstin").value("29ABCDE1234F1Z5"))
                .andExpect(jsonPath("$.stateCode").value("29"))
                .andExpect(jsonPath("$.stateName").value("Karnataka"))
                .andExpect(jsonPath("$.registered").value(true));

        verify(shopTaxProfileService)
                .updateTaxProfile(any(ShopTaxProfileRequest.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createTaxProfile_shouldReturnForbidden_whenUserIsNotOwner()
            throws Exception {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("27");
        request.setStateName("Maharashtra");
        request.setRegistered(true);

        mockMvc.perform(post("/api/v1/shop/tax-profile")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(shopTaxProfileService);
    }

    @Test
    @WithMockUser(roles = "OWNER")
    void createTaxProfile_shouldReturnBadRequest_whenStateCodeIsInvalid()
            throws Exception {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("INVALID");
        request.setStateName("Maharashtra");
        request.setRegistered(true);

        mockMvc.perform(post("/api/v1/shop/tax-profile")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(shopTaxProfileService);
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void getTaxProfile_shouldReturnForbidden_whenUserIsNotOwner()
            throws Exception {

        mockMvc.perform(get("/api/v1/shop/tax-profile"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(shopTaxProfileService);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updateTaxProfile_shouldReturnForbidden_whenUserIsNotOwner()
            throws Exception {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("29ABCDE1234F1Z5");
        request.setStateCode("29");
        request.setStateName("Karnataka");
        request.setRegistered(true);

        mockMvc.perform(put("/api/v1/shop/tax-profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(shopTaxProfileService);
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void cashierCannotCreateShopTaxProfile_shouldReturnForbidden()
            throws Exception {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("27");
        request.setStateName("Maharashtra");
        request.setRegistered(true);

        mockMvc.perform(post("/api/v1/shop/tax-profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(shopTaxProfileService);
    }



}

