
package com.shopledger.customer.service;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.customer.dto.CustomerRequest;
import com.shopledger.customer.dto.CustomerResponse;
import com.shopledger.customer.entity.CustomerEntity;
import com.shopledger.customer.repository.CustomerRepository;
import com.shopledger.customer.service.impl.CustomerServiceImpl;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ShopRepository shopRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private ShopEntity shop;

    @BeforeEach
    void setUp() {
        shop = new ShopEntity();
        shop.setId(1L);

        when(currentUserService.getCurrentShopId()).thenReturn(1L);
    }

    @Test
    void createCustomer_shouldCreateCustomerSuccessfully() {

        CustomerRequest request = new CustomerRequest();
        request.setName(" Rahul Sharma ");
        request.setPhone("9876543210");
        request.setEmail("rahul@gmail.com");
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        when(shopRepository.findById(1L))
                .thenReturn(Optional.of(shop));

        when(customerRepository.existsByPhoneAndShop_Id(
                "9876543210", 1L))
                .thenReturn(false);

        when(customerRepository.save(any(CustomerEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response =
                customerService.createCustomer(request);

        assertNotNull(response);
        assertEquals("Rahul Sharma", response.getName());
        assertEquals("9876543210", response.getPhone());
        assertEquals("rahul@gmail.com", response.getEmail());
        assertEquals("27", response.getStateCode());
        assertEquals("Maharashtra", response.getStateName());

        ArgumentCaptor<CustomerEntity> captor =
                ArgumentCaptor.forClass(CustomerEntity.class);

        verify(customerRepository).save(captor.capture());

        assertEquals("Rahul Sharma", captor.getValue().getName());
        assertEquals(shop, captor.getValue().getShop());

        verify(shopRepository).findById(1L);
    }

    @Test
    void createCustomer_shouldThrowExceptionWhenPhoneAlreadyExists() {

        CustomerRequest request = new CustomerRequest();
        request.setName("Rahul Sharma");
        request.setPhone("9876543210");

        when(shopRepository.findById(1L))
                .thenReturn(Optional.of(shop));

        when(customerRepository.existsByPhoneAndShop_Id(
                "9876543210", 1L))
                .thenReturn(true);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> customerService.createCustomer(request)
        );

        assertEquals(
                "CUSTOMER_PHONE_ALREADY_EXISTS",
                exception.getErrorCode()
        );

        verify(customerRepository, never()).save(any());
    }


    @Test
    void updateCustomer_shouldUpdateSuccessfully() {

        CustomerEntity existingCustomer = new CustomerEntity();
        existingCustomer.setId(100L);
        existingCustomer.setShop(shop);
        existingCustomer.setName("Old Name");
        existingCustomer.setPhone("9876543210");

        CustomerRequest request = new CustomerRequest();
        request.setName("Rahul Sharma");
        request.setPhone("9123456780");
        request.setEmail("rahul@gmail.com");
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        when(customerRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.existsByPhoneAndShop_IdAndIdNot(
                "9123456780", 1L, 100L))
                .thenReturn(false);

        when(customerRepository.save(any(CustomerEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response =
                customerService.updateCustomer(100L, request);

        assertEquals("Rahul Sharma", response.getName());
        assertEquals("9123456780", response.getPhone());
        assertEquals("rahul@gmail.com", response.getEmail());

        verify(customerRepository).save(existingCustomer);
    }

    @Test
    void updateCustomer_shouldRejectDuplicatePhoneNumber() {

        CustomerEntity existingCustomer = new CustomerEntity();
        existingCustomer.setId(100L);
        existingCustomer.setShop(shop);

        CustomerRequest request = new CustomerRequest();
        request.setName("Rahul Sharma");
        request.setPhone("9123456780");

        when(customerRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.existsByPhoneAndShop_IdAndIdNot(
                "9123456780", 1L, 100L))
                .thenReturn(true);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> customerService.updateCustomer(100L, request)
        );

        assertEquals(
                "CUSTOMER_PHONE_ALREADY_EXISTS",
                exception.getErrorCode()
        );

        verify(customerRepository, never()).save(any());
    }

    @Test
    void updateCustomer_shouldThrowExceptionWhenCustomerDoesNotBelongToShop() {

        CustomerRequest request = new CustomerRequest();
        request.setName("Rahul Sharma");

        when(customerRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> customerService.updateCustomer(100L, request)
        );

        assertEquals("CUSTOMER_NOT_FOUND", exception.getErrorCode());

        verify(customerRepository, never()).save(any());
    }


    @Test
    void getCustomerById_shouldReturnCustomerSuccessfully() {

        CustomerEntity customer = new CustomerEntity();
        customer.setId(100L);
        customer.setShop(shop);
        customer.setName("Rahul Sharma");
        customer.setPhone("9876543210");

        when(customerRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.of(customer));

        CustomerResponse response =
                customerService.getCustomerById(100L);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("Rahul Sharma", response.getName());
        assertEquals("9876543210", response.getPhone());

        verify(customerRepository).findByIdAndShop_Id(100L, 1L);
    }

    @Test
    void getCustomerById_shouldThrowExceptionWhenCustomerNotFound() {

        when(customerRepository.findByIdAndShop_Id(100L, 1L))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> customerService.getCustomerById(100L)
        );

        assertEquals("CUSTOMER_NOT_FOUND", exception.getErrorCode());
    }

    @Test
    void searchCustomers_shouldReturnMatchingCustomers() {

        CustomerEntity customer = new CustomerEntity();
        customer.setId(100L);
        customer.setShop(shop);
        customer.setName("Rahul Sharma");

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 10);

        org.springframework.data.domain.Page<CustomerEntity> customerPage =
                new org.springframework.data.domain.PageImpl<>(
                        java.util.List.of(customer), pageable, 1
                );

        when(customerRepository
                .findAllByShop_IdAndNameContainingIgnoreCase(
                        1L, "Rahul", pageable))
                .thenReturn(customerPage);

        var result = customerService.searchCustomers("Rahul", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Rahul Sharma", result.getContent().get(0).getName());

        verify(customerRepository)
                .findAllByShop_IdAndNameContainingIgnoreCase(
                       1L , "Rahul", pageable);
    }


    @Test
    void createCustomer_shouldRejectInvalidStateCode() {

        CustomerRequest request = new CustomerRequest();
        request.setName("Rahul Sharma");
        request.setStateCode("99");
        request.setStateName("Unknown State");

        when(shopRepository.findById(1L))
                .thenReturn(Optional.of(shop));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> customerService.createCustomer(request)
        );

        assertEquals("INVALID_CUSTOMER_STATE", exception.getErrorCode());

        verify(customerRepository, never()).save(any());
    }

    @Test
    void createCustomer_shouldRejectStateCodeWithoutStateName() {

        CustomerRequest request = new CustomerRequest();
        request.setName("Rahul Sharma");
        request.setStateCode("27");

        when(shopRepository.findById(1L))
                .thenReturn(Optional.of(shop));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> customerService.createCustomer(request)
        );

        assertEquals("INVALID_CUSTOMER_STATE", exception.getErrorCode());

        verify(customerRepository, never()).save(any());
    }

    @Test
    void createCustomer_shouldRejectMismatchedStateCodeAndName() {

        CustomerRequest request = new CustomerRequest();
        request.setName("Rahul Sharma");
        request.setStateCode("27");
        request.setStateName("Karnataka");

        when(shopRepository.findById(1L))
                .thenReturn(Optional.of(shop));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> customerService.createCustomer(request)
        );

        assertEquals("INVALID_CUSTOMER_STATE", exception.getErrorCode());

        verify(customerRepository, never()).save(any());
    }

    @Test
    void createCustomer_shouldNormalizeStateNameCorrectly() {

        CustomerRequest request = new CustomerRequest();
        request.setName("Rahul Sharma");
        request.setStateCode("27");
        request.setStateName("maharashtra");

        when(shopRepository.findById(1L))
                .thenReturn(Optional.of(shop));

        when(customerRepository.save(any(CustomerEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response =
                customerService.createCustomer(request);

        assertEquals("27", response.getStateCode());
        assertEquals("Maharashtra", response.getStateName());
    }


    @Test
    void getAllCustomers_shouldReturnPaginatedCustomers() {

        CustomerEntity customer = new CustomerEntity();
        customer.setId(100L);
        customer.setShop(shop);
        customer.setName("Rahul Sharma");

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 10);

        org.springframework.data.domain.Page<CustomerEntity> customerPage =
                new org.springframework.data.domain.PageImpl<>(
                        java.util.List.of(customer), pageable, 1
                );

        when(customerRepository.findAllByShop_Id(1L, pageable))
                .thenReturn(customerPage);

        var result = customerService.getAllCustomers(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Rahul Sharma", result.getContent().get(0).getName());

        verify(customerRepository).findAllByShop_Id(1L, pageable);
    }

    @Test
    void searchCustomers_shouldReturnAllCustomersWhenSearchIsBlank() {

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 10);

        org.springframework.data.domain.Page<CustomerEntity> emptyPage =
                org.springframework.data.domain.Page.empty(pageable);

        when(customerRepository.findAllByShop_Id(1L, pageable))
                .thenReturn(emptyPage);

        var result = customerService.searchCustomers("   ", pageable);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());

        verify(customerRepository).findAllByShop_Id(1L, pageable);
    }

    @Test
    void createCustomer_shouldThrowExceptionWhenShopNotFound() {

        CustomerRequest request = new CustomerRequest();
        request.setName("Rahul Sharma");

        when(shopRepository.findById(1L))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> customerService.createCustomer(request)
        );

        assertEquals("SHOP_NOT_FOUND", exception.getErrorCode());

        verify(customerRepository, never()).save(any());
    }

    @Test
    void createCustomer_shouldAllowCustomerWithoutPhoneNumber() {

        CustomerRequest request = new CustomerRequest();
        request.setName("Walk-in Customer");

        when(shopRepository.findById(1L))
                .thenReturn(Optional.of(shop));

        when(customerRepository.save(any(CustomerEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response =
                customerService.createCustomer(request);

        assertEquals("Walk-in Customer", response.getName());
        assertNull(response.getPhone());

        verify(customerRepository).save(any(CustomerEntity.class));
    }


}
