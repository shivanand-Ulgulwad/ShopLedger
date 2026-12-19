
package com.shopledger.shop.validation;

import com.shopledger.shop.dto.ShopTaxProfileRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

public class ShopTaxProfileValidatorTest {

    private static ValidatorFactory factory;
    public static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldAcceptValidGstinForRegisteredShop() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(true);
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectMissingGstinForRegisteredShop() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(true);
        request.setGstin(null);
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
                "gstin",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectInvalidGstinForRegisteredShop() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(true);
        request.setGstin("INVALID123");
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
                "gstin",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldAcceptUnregisteredShopWithoutGstin() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldAcceptUnregisteredShopWithGstin() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectMissingStateCode() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode(null);
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
                "stateCode",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectStateCodeWithMoreThanTwoCharacters() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("276");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("stateCode")
                )
        );
        assertEquals(
                "stateCode",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectBlankStateCode() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("  ");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("stateCode")
                )
        );
        assertEquals(
                "stateCode",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectMissingStateName() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("27");
        request.setStateName(null);

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
                "stateName",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectStateNameExceeding100Characters() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("27");
        request.setStateName("A".repeat(101));

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
                "stateName",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectNullRegistrationStatus() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(null);
        request.setGstin(null);
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
                "registered",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectEmptyStateName() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("27");
        request.setStateName("");

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
                "stateName",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectBlankStateName() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("27");
        request.setStateName("   ");

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("stateName")
                )
        );
    }


    @Test
    void shouldRejectStateCodeWithLessThanTwoCharacters() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("2");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("stateCode")
                )
        );
        assertEquals(
                "stateCode",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectNonNumericStateCode() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("A@");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
                "stateCode",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldAcceptValidTwoDigitStateCode() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(false);
        request.setGstin(null);
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldAcceptCompleteValidShopTaxProfileRequest() {

        ShopTaxProfileRequest request = new ShopTaxProfileRequest();
        request.setRegistered(true);
        request.setGstin("27ABCDE1234F1Z5");
        request.setStateCode("27");
        request.setStateName("Maharashtra");

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }



}

