package com.shopledger.product.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class ProductTaxDetailRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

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
    void shouldAcceptValidProductTaxDetailRequest() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectMissingProductId() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(null);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
                "productId",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectZeroProductId() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(0L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("productId")
                )
        );
    }

    @Test
    void shouldRejectNegativeProductId() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(-1L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("productId")
                )
        );
    }

    @Test
    void shouldRejectMissingHsnCode() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode(null);
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("hsnCode")
                )
        );
    }

    @Test
    void shouldRejectEmptyHsnCode() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("");
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("hsnCode")
                )
        );
    }

    @Test
    void shouldRejectBlankHsnCode() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("   ");
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("hsnCode")
                )
        );
    }

    @Test
    void shouldRejectHsnCodeExceeding20Characters() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("123456789012345678901");
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("hsnCode")
                )
        );
    }

    @Test
    void shouldAcceptHsnCodeWith20Characters() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("12345678901234567890");
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectMissingGstRate() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("847130");
        request.setGstRate(null);

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("gstRate")
                )
        );
    }

    @Test
    void shouldRejectNegativeGstRate() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("-5.00"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("gstRate")
                )
        );
    }

    @Test
    void shouldRejectGstRateAbove100() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("101.00"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("gstRate")
                )
        );
    }

    @Test
    void shouldRejectGstRateWithMoreThanTwoDecimalPlaces() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("18.555"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("gstRate")
                )
        );
    }

    @Test
    void shouldAcceptGstRateOf100() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("100.00"));

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldAcceptZeroGstRate() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("0.00"));

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectGstRateWithMoreThanThreeIntegerDigits() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("1000.00"));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().allMatch(
                        violation -> violation.getPropertyPath()
                                .toString()
                                .equals("gstRate")
                )
        );
    }

    @Test
    void shouldAcceptValidDecimalGstRate() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(1L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("5.50"));

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldAcceptCompleteValidProductTaxDetailRequest() {

        ProductTaxDetailRequest request = new ProductTaxDetailRequest();
        request.setProductId(10L);
        request.setHsnCode("847130");
        request.setGstRate(new BigDecimal("18.00"));

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }


}
