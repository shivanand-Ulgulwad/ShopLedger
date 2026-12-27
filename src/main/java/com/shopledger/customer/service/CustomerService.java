
package com.shopledger.customer.service;

import com.shopledger.customer.dto.CustomerRequest;
import com.shopledger.customer.dto.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    CustomerResponse updateCustomer(Long customerId, CustomerRequest request);

    CustomerResponse getCustomerById(Long customerId);

    Page<CustomerResponse> getAllCustomers(Pageable pageable);

    Page<CustomerResponse> searchCustomers(
            String name,
            Pageable pageable
    );
}
