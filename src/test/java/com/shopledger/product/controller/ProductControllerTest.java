
package com.shopledger.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopledger.common.exception.ApiException;
import com.shopledger.common.exception.GlobalExceptionHandler;
import com.shopledger.product.dto.CreateProductRequest;
import com.shopledger.product.dto.ProductResponse;
import com.shopledger.product.dto.UpdateProductRequest;
import com.shopledger.product.service.ProductService;
import com.shopledger.auth.service.JwtService;
import com.shopledger.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.shopledger.common.config.SecurityConfig;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;


    @Test
    @WithMockUser(roles = "OWNER")
    void createProduct_shouldReturn201Created() throws Exception {

        CreateProductRequest request = new CreateProductRequest(
                "Rice 5kg",
                "Premium quality rice",
                "RICE-001",
                "8901234567891",
                new BigDecimal("300.00"),
                new BigDecimal("380.00"),
                20,
                1L
        );

        ProductResponse response = new ProductResponse(
                2L,
                1L,
                "Groceries",
                "Rice 5kg",
                "Premium quality rice",
                "RICE-001",
                "8901234567891",
                new BigDecimal("300.00"),
                new BigDecimal("380.00"),
                20,
                true,
                Instant.parse("2026-12-12T15:00:00Z")
        );

        when(productService.createProduct(any(CreateProductRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Rice 5kg"))
                .andExpect(jsonPath("$.sku").value("RICE-001"))
                .andExpect(jsonPath("$.categoryName").value("Groceries"))
                .andExpect(jsonPath("$.active").value(true));

        verify(productService).createProduct(any(CreateProductRequest.class));
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void createProduct_withInvalidRequest_shouldReturn400() throws Exception {

        CreateProductRequest request = new CreateProductRequest(
                "",
                "Invalid product",
                "",
                "123456",
                new BigDecimal("-10.00"),
                new BigDecimal("100.00"),
                -5,
                1L
        );

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }



    @Test
    @WithMockUser(roles = "CASHIER")
    void getProductById_shouldReturn200OK() throws Exception {

        ProductResponse response = new ProductResponse(
                1L,
                1L,
                "Groceries",
                "Wireless Mouse Pro",
                "Bluetooth rechargeable wireless mouse",
                "MOUSE-001",
                "8901234567890",
                new BigDecimal("500.00"),
                new BigDecimal("799.00"),
                30,
                false,
                Instant.parse("2026-12-12T15:06:35.878366Z")
        );

        when(productService.getProductById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Wireless Mouse Pro"))
                .andExpect(jsonPath("$.sku").value("MOUSE-001"))
                .andExpect(jsonPath("$.active").value(false));

        verify(productService).getProductById(1L);
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void getProductById_whenProductNotFound_shouldReturn404() throws Exception {

        when(productService.getProductById(9999L))
                .thenThrow(new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_NOT_FOUND",
                        "Product not found"
                ));

        mockMvc.perform(get("/api/v1/products/9999"))
                .andExpect(status().isNotFound());

        verify(productService).getProductById(9999L);
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void updateProduct_shouldReturn200OK() throws Exception {

        UpdateProductRequest request = new UpdateProductRequest(
                "Wireless Mouse Pro",
                "Updated rechargeable wireless mouse",
                "MOUSE-001",
                "8901234567890",
                new BigDecimal("550.00"),
                new BigDecimal("850.00"),
                35,
                1L
        );

        ProductResponse response = new ProductResponse(
                1L,
                1L,
                "Groceries",
                "Wireless Mouse Pro",
                "Updated rechargeable wireless mouse",
                "MOUSE-001",
                "8901234567890",
                new BigDecimal("550.00"),
                new BigDecimal("850.00"),
                35,
                true,
                Instant.parse("2026-12-12T15:06:35.878366Z")
        );

        when(productService.updateProduct(
                eq(1L),
                any(UpdateProductRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/products/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Wireless Mouse Pro"))
                .andExpect(jsonPath("$.sellingPrice").value(850.00))
                .andExpect(jsonPath("$.stockQuantity").value(35));

        verify(productService).updateProduct(
                eq(1L),
                any(UpdateProductRequest.class)
        );
    }


    @Test
    @WithMockUser(roles = "OWNER")
    void deactivateProduct_shouldReturn204NoContent() throws Exception {

        doNothing().when(productService).deactivateProduct(1L);

        mockMvc.perform(patch("/api/v1/products/1/deactivate")
                        .with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(productService).deactivateProduct(1L);
    }


    @Test
    @WithMockUser(roles = "CASHIER")
    void createProduct_asCashier_shouldReturn403Forbidden() throws Exception {

        CreateProductRequest request = new CreateProductRequest(
                "Rice 5kg",
                "Premium quality rice",
                "RICE-001",
                "8901234567891",
                new BigDecimal("300.00"),
                new BigDecimal("380.00"),
                20,
                1L
        );

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productService);
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void updateProduct_asCashier_shouldReturn403Forbidden() throws Exception {

        UpdateProductRequest request = new UpdateProductRequest(
                "Updated Rice",
                "Updated description",
                "RICE-001",
                "8901234567891",
                new BigDecimal("300.00"),
                new BigDecimal("380.00"),
                20,
                1L
        );

        mockMvc.perform(put("/api/v1/products/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productService);
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void deactivateProduct_asCashier_shouldReturn403Forbidden() throws Exception {

        mockMvc.perform(patch("/api/v1/products/1/deactivate")
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productService);
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void getProducts_asCashier_shouldReturn200() throws Exception {

        when(productService.getProducts(
                any(),
                any(),
                anyBoolean(),
                any(Pageable.class)
        )).thenReturn(Page.empty());

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk());

        verify(productService).getProducts(
                isNull(),
                isNull(),
                eq(true),
                any(Pageable.class)
        );
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void getProducts_withNegativePage_shouldReturnBadRequest() throws Exception {

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());

        verify(productService, never()).getProducts(
                any(), any(), anyBoolean(), any(Pageable.class)
        );
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void getProducts_withSizeBelowMinimum_shouldReturnBadRequest() throws Exception {

        mockMvc.perform(get("/api/v1/products")
                        .param("size", "0"))
                .andExpect(status().isBadRequest());

        verify(productService, never()).getProducts(
                any(), any(), anyBoolean(), any(Pageable.class)
        );
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void getProducts_withSizeAboveMaximum_shouldReturnBadRequest() throws Exception {

        mockMvc.perform(get("/api/v1/products")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());

        verify(productService, never()).getProducts(
                any(), any(), anyBoolean(), any(Pageable.class)
        );
    }

    @Test
    @WithMockUser(roles = "CASHIER")
    void getProducts_withInvalidSortBy_shouldReturnBadRequest() throws Exception {

        mockMvc.perform(get("/api/v1/products")
                        .param("sortBy", "invalidField"))
                .andExpect(status().isBadRequest());

        verify(productService, never()).getProducts(
                any(), any(), anyBoolean(), any(Pageable.class)
        );
    }


}
