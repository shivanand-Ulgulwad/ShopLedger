
package com.shopledger.customer.service.impl;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.customer.dto.CustomerRequest;
import com.shopledger.customer.dto.CustomerResponse;
import com.shopledger.customer.entity.CustomerEntity;
import com.shopledger.customer.repository.CustomerRepository;
import com.shopledger.customer.service.CustomerService;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final ShopRepository shopRepository;
    private final CurrentUserService currentUserService;

    private static final Map<String, String> INDIAN_STATES = Map.ofEntries(
            Map.entry("01", "Jammu and Kashmir"),
            Map.entry("02", "Himachal Pradesh"),
            Map.entry("03", "Punjab"),
            Map.entry("04", "Chandigarh"),
            Map.entry("05", "Uttarakhand"),
            Map.entry("06", "Haryana"),
            Map.entry("07", "Delhi"),
            Map.entry("08", "Rajasthan"),
            Map.entry("09", "Uttar Pradesh"),
            Map.entry("10", "Bihar"),
            Map.entry("11", "Sikkim"),
            Map.entry("12", "Arunachal Pradesh"),
            Map.entry("13", "Nagaland"),
            Map.entry("14", "Manipur"),
            Map.entry("15", "Mizoram"),
            Map.entry("16", "Tripura"),
            Map.entry("17", "Meghalaya"),
            Map.entry("18", "Assam"),
            Map.entry("19", "West Bengal"),
            Map.entry("20", "Jharkhand"),
            Map.entry("21", "Odisha"),
            Map.entry("22", "Chhattisgarh"),
            Map.entry("23", "Madhya Pradesh"),
            Map.entry("24", "Gujarat"),
            Map.entry("26", "Dadra and Nagar Haveli and Daman and Diu"),
            Map.entry("27", "Maharashtra"),
            Map.entry("28", "Andhra Pradesh"),
            Map.entry("29", "Karnataka"),
            Map.entry("30", "Goa"),
            Map.entry("31", "Lakshadweep"),
            Map.entry("32", "Kerala"),
            Map.entry("33", "Tamil Nadu"),
            Map.entry("34", "Puducherry"),
            Map.entry("35", "Andaman and Nicobar Islands"),
            Map.entry("36", "Telangana"),
            Map.entry("37", "Andhra Pradesh"),
            Map.entry("38", "Ladakh")
    );

    @Override
    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {

        Long shopId = currentUserService.getCurrentShopId();

        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "SHOP_NOT_FOUND",
                        "Shop not found"
                ));

        validateCustomer(request);
        validateState(request);

        String phone = normalize(request.getPhone());

        if (phone != null &&
                customerRepository.existsByPhoneAndShop_Id(phone, shopId)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "CUSTOMER_PHONE_ALREADY_EXISTS",
                    "Customer with this phone number already exists"
            );
        }

        CustomerEntity customer = new CustomerEntity();
        customer.setShop(shop);

        mapRequestToEntity(request, customer);

        return mapToResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerResponse updateCustomer(
            Long customerId,
            CustomerRequest request
    ) {

        Long shopId = currentUserService.getCurrentShopId();

        CustomerEntity customer = customerRepository
                .findByIdAndShop_Id(customerId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CUSTOMER_NOT_FOUND",
                        "Customer not found"
                ));

        validateCustomer(request);
        validateState(request);

        String phone = normalize(request.getPhone());

        if (phone != null &&
                customerRepository.existsByPhoneAndShop_IdAndIdNot(
                        phone, shopId, customerId)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "CUSTOMER_PHONE_ALREADY_EXISTS",
                    "Another customer with this phone number already exists"
            );
        }

        mapRequestToEntity(request, customer);

        return mapToResponse(customerRepository.save(customer));
    }

    @Override
    public CustomerResponse getCustomerById(Long customerId) {

        Long shopId = currentUserService.getCurrentShopId();

        CustomerEntity customer = customerRepository
                .findByIdAndShop_Id(customerId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CUSTOMER_NOT_FOUND",
                        "Customer not found"
                ));

        return mapToResponse(customer);
    }

    @Override
    public Page<CustomerResponse> getAllCustomers(Pageable pageable) {

        Long shopId = currentUserService.getCurrentShopId();

        return customerRepository.findAllByShop_Id(shopId, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<CustomerResponse> searchCustomers(
            String name,
            Pageable pageable
    ) {

        Long shopId = currentUserService.getCurrentShopId();

        if (!StringUtils.hasText(name)) {
            return getAllCustomers(pageable);
        }

        return customerRepository
                .findAllByShop_IdAndNameContainingIgnoreCase(
                        shopId,
                        name.trim(),
                        pageable
                )
                .map(this::mapToResponse);
    }

    private void validateCustomer(CustomerRequest request) {

        if (!StringUtils.hasText(request.getName())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "CUSTOMER_NAME_REQUIRED",
                    "Customer name is required"
            );
        }

        request.setName(request.getName().trim());
    }

    private void validateState(CustomerRequest request) {

        String stateCode = normalize(request.getStateCode());
        String stateName = normalize(request.getStateName());

        if (stateCode == null && stateName == null) {
            return;
        }

        if (stateCode == null || stateName == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_CUSTOMER_STATE",
                    "Both state code and state name are required"
            );
        }

        String expectedStateName = INDIAN_STATES.get(stateCode);

        if (expectedStateName == null ||
                !expectedStateName.equalsIgnoreCase(stateName)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_CUSTOMER_STATE",
                    "State code and state name do not match a valid Indian state"
            );
        }

        request.setStateCode(stateCode);
        request.setStateName(expectedStateName);
    }

    private void mapRequestToEntity(
            CustomerRequest request,
            CustomerEntity customer
    ) {
        customer.setName(request.getName());
        customer.setPhone(normalize(request.getPhone()));
        customer.setEmail(normalize(request.getEmail()));
        customer.setAddress(normalize(request.getAddress()));
        customer.setCity(normalize(request.getCity()));
        customer.setStateCode(normalize(request.getStateCode()));
        customer.setStateName(normalize(request.getStateName()));
        customer.setPincode(normalize(request.getPincode()));
    }

    private CustomerResponse mapToResponse(CustomerEntity customer) {

        CustomerResponse response = new CustomerResponse();

        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setPhone(customer.getPhone());
        response.setEmail(customer.getEmail());
        response.setAddress(customer.getAddress());
        response.setCity(customer.getCity());
        response.setStateCode(customer.getStateCode());
        response.setStateName(customer.getStateName());
        response.setPincode(customer.getPincode());
        response.setCreatedAt(customer.getCreatedAt());

        return response;
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
