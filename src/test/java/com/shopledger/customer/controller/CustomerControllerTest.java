
package com.shopledger.customer.controller;

import com.shopledger.customer.dto.CustomerRequest;
import com.shopledger.customer.dto.CustomerResponse;
import com.shopledger.customer.service.CustomerService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.common.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    private CustomerResponse createResponse() {
        CustomerResponse response = new CustomerResponse();
        response.setId(101L);
        response.setName("Rahul Sharma");
        response.setPhone("9876543210");
        response.setEmail("rahul@gmail.com");
        response.setStateCode("27");
        response.setStateName("Maharashtra");
        return response;
    }

    @Test
    void shouldCreateCustomerSuccessfully() throws Exception {

        when(customerService.createCustomer(any(CustomerRequest.class)))
                .thenReturn(createResponse());

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Rahul Sharma",
                                    "phone": "9876543210",
                                    "email": "rahul@gmail.com",
                                    "stateCode": "27",
                                    "stateName": "Maharashtra"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("Rahul Sharma"))
                .andExpect(jsonPath("$.phone").value("9876543210"))
                .andExpect(jsonPath("$.stateCode").value("27"));

        verify(customerService).createCustomer(any(CustomerRequest.class));
    }

    @Test
    void shouldGetCustomerByIdSuccessfully() throws Exception {

        when(customerService.getCustomerById(101L))
                .thenReturn(createResponse());

        mockMvc.perform(get("/api/v1/customers/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("Rahul Sharma"));

        verify(customerService).getCustomerById(101L);
    }

    @Test
    void shouldReturn404WhenCustomerDoesNotExist() throws Exception {

        when(customerService.getCustomerById(999L))
                .thenThrow(new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CUSTOMER_NOT_FOUND",
                        "Customer was not found"
                ));

        mockMvc.perform(get("/api/v1/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("CUSTOMER_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Customer was not found"));

        verify(customerService).getCustomerById(999L);
    }

    @Test
    void shouldRejectCustomerWhenNameIsMissing() throws Exception {

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "phone": "9876543210"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));

        verifyNoInteractions(customerService);
    }

    @Test
    void shouldGetCustomersWithPaginationSuccessfully() throws Exception {

        CustomerResponse response = createResponse();

        Page<CustomerResponse> customerPage = new PageImpl<>(
                List.of(response),
                PageRequest.of(0, 10),
                1
        );

        when(customerService.getAllCustomers(any(PageRequest.class)))
                .thenReturn(customerPage);

        mockMvc.perform(get("/api/v1/customers")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "name")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(101))
                .andExpect(jsonPath("$.content[0].name").value("Rahul Sharma"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(customerService).getAllCustomers(any(PageRequest.class));
    }

    @Test
    void shouldSearchCustomersSuccessfully() throws Exception {

        CustomerResponse response = createResponse();

        Page<CustomerResponse> customerPage = new PageImpl<>(
                List.of(response),
                PageRequest.of(0, 10),
                1
        );

        when(customerService.searchCustomers(
                eq("Rahul"), any(PageRequest.class)))
                .thenReturn(customerPage);

        mockMvc.perform(get("/api/v1/customers")
                        .param("search", "Rahul"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Rahul Sharma"));

        verify(customerService).searchCustomers(
                eq("Rahul"), any(PageRequest.class));
    }
}
