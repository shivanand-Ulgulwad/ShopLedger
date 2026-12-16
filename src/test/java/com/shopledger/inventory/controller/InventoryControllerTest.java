package com.shopledger.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopledger.inventory.dto.InventoryMovementResponse;
import com.shopledger.inventory.dto.StockAdjustmentRequest;
import com.shopledger.inventory.dto.StockMovementRequest;
import com.shopledger.inventory.entity.InventoryMovementType;
import com.shopledger.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.shopledger.common.config.SecurityConfig;
import com.shopledger.common.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Import;
import com.shopledger.auth.service.JwtService;
import com.shopledger.user.repository.UserRepository;

import java.util.List;


@WebMvcTest(InventoryController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryService inventoryService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    @WithMockUser(roles = "OWNER")
    void stockIn_shouldReturnCreated_whenRequestIsValid() throws Exception {

        // Arrange
        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(10L);
        request.setQuantity(20);
        request.setReason("New stock received");

        InventoryMovementResponse response = new InventoryMovementResponse();
        response.setId(1L);
        response.setProductId(10L);
        response.setProductName("Rice");
        response.setMovementType(InventoryMovementType.IN);
        response.setQuantity(20);
        response.setPreviousStock(50);
        response.setNewStock(70);
        response.setReason("New stock received");

        when(inventoryService.stockIn(org.mockito.ArgumentMatchers.any(StockMovementRequest.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/v1/inventory/stock-in")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productId").value(10))
                .andExpect(jsonPath("$.productName").value("Rice"))
                .andExpect(jsonPath("$.movementType").value("IN"))
                .andExpect(jsonPath("$.quantity").value(20))
                .andExpect(jsonPath("$.previousStock").value(50))
                .andExpect(jsonPath("$.newStock").value(70));
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void stockOut_shouldReturnCreated_whenRequestIsValid() throws Exception {

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(10L);
        request.setQuantity(15);
        request.setReason("Customer purchase");

        InventoryMovementResponse response = new InventoryMovementResponse();
        response.setId(2L);
        response.setProductId(10L);
        response.setProductName("Rice");
        response.setMovementType(InventoryMovementType.OUT);
        response.setQuantity(15);
        response.setPreviousStock(70);
        response.setNewStock(55);
        response.setReason("Customer purchase");

        when(inventoryService.stockOut(
                org.mockito.ArgumentMatchers.any(StockMovementRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/inventory/stock-out")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.productId").value(10))
                .andExpect(jsonPath("$.productName").value("Rice"))
                .andExpect(jsonPath("$.movementType").value("OUT"))
                .andExpect(jsonPath("$.quantity").value(15))
                .andExpect(jsonPath("$.previousStock").value(70))
                .andExpect(jsonPath("$.newStock").value(55));
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void adjustStock_shouldReturnCreated_whenRequestIsValid() throws Exception {

        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setProductId(10L);
        request.setNewStock(43);
        request.setReason("Physical stock count correction");

        InventoryMovementResponse response = new InventoryMovementResponse();
        response.setId(3L);
        response.setProductId(10L);
        response.setProductName("Rice");
        response.setMovementType(InventoryMovementType.ADJUSTMENT);
        response.setQuantity(-12);
        response.setPreviousStock(55);
        response.setNewStock(43);
        response.setReason("Physical stock count correction");

        when(inventoryService.adjustStock(
                org.mockito.ArgumentMatchers.any(StockAdjustmentRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/inventory/adjust")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.productId").value(10))
                .andExpect(jsonPath("$.productName").value("Rice"))
                .andExpect(jsonPath("$.movementType").value("ADJUSTMENT"))
                .andExpect(jsonPath("$.quantity").value(-12))
                .andExpect(jsonPath("$.previousStock").value(55))
                .andExpect(jsonPath("$.newStock").value(43));
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void getMovementHistory_shouldReturnOk_whenHistoryExists() throws Exception {

        InventoryMovementResponse response = new InventoryMovementResponse();
        response.setId(1L);
        response.setProductId(10L);
        response.setProductName("Rice");
        response.setMovementType(InventoryMovementType.IN);
        response.setQuantity(20);
        response.setPreviousStock(50);
        response.setNewStock(70);
        response.setReason("New stock received");

        when(inventoryService.getMovementHistory(10L))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/inventory/products/10/history")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].productId").value(10))
                .andExpect(jsonPath("$[0].productName").value("Rice"))
                .andExpect(jsonPath("$[0].movementType").value("IN"))
                .andExpect(jsonPath("$[0].quantity").value(20))
                .andExpect(jsonPath("$[0].previousStock").value(50))
                .andExpect(jsonPath("$[0].newStock").value(70));
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void stockIn_shouldReturnBadRequest_whenQuantityIsZero() throws Exception {

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(10L);
        request.setQuantity(0);
        request.setReason("Invalid stock quantity");

        mockMvc.perform(post("/api/v1/inventory/stock-in")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void stockIn_shouldNotCallService_whenQuantityIsZero() throws Exception {

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(10L);
        request.setQuantity(0);
        request.setReason("Invalid stock quantity");

        mockMvc.perform(post("/api/v1/inventory/stock-in")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }


    @Test
    @WithMockUser(roles = "CASHIER")
    void stockIn_shouldReturnForbidden_whenUserIsCashier() throws Exception {

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(10L);
        request.setQuantity(20);
        request.setReason("New stock received");

        mockMvc.perform(post("/api/v1/inventory/stock-in")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(inventoryService);
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void adjustStock_shouldReturnForbidden_whenUserIsCashier() throws Exception {
        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setProductId(10L);
        request.setNewStock(50);
        request.setReason("Physical stock count");

        mockMvc.perform(post("/api/v1/inventory/adjust")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(inventoryService);
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void getMovementHistory_shouldReturnOk_whenUserIsCashier() throws Exception {

        when(inventoryService.getMovementHistory(10L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/inventory/products/10/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(inventoryService).getMovementHistory(10L);
    }

    @Test
    @WithMockUser(roles = "OWNER")
    void stockIn_shouldReturnBadRequest_whenQuantityIsNegative() throws Exception {
        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(10L);
        request.setQuantity(-5);
        request.setReason("Invalid quantity");

        mockMvc.perform(post("/api/v1/inventory/stock-in")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }

    @Test
    @WithMockUser(roles = "OWNER")
    void stockIn_shouldReturnBadRequest_whenProductIdIsNull() throws Exception {
        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(null);
        request.setQuantity(20);
        request.setReason("New stock received");

        mockMvc.perform(post("/api/v1/inventory/stock-in")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }

    @Test
    @WithMockUser(roles = "OWNER")
    void adjustStock_shouldReturnBadRequest_whenProductIdIsNull() throws Exception {
        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setProductId(null);
        request.setNewStock(50);
        request.setReason("Physical stock count");

        mockMvc.perform(post("/api/v1/inventory/adjust")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }

    @Test
    @WithMockUser(roles = "OWNER")
    void adjustStock_shouldReturnBadRequest_whenNewStockIsNegative() throws Exception {
        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setProductId(10L);
        request.setNewStock(-5);
        request.setReason("Invalid physical count");

        mockMvc.perform(post("/api/v1/inventory/adjust")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }
}
