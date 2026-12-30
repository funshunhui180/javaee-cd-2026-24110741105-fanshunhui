package com.example.tax.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 纳税人识别号（税号）后端校验：必须为 15 位数字。
 */
class TaxpayerValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private Set<ConstraintViolation<Taxpayer>> validate(String taxpayerIdentifyNo) {
        Taxpayer taxpayer = new Taxpayer();
        taxpayer.setTaxpayerIdentifyNo(taxpayerIdentifyNo);
        return validator.validate(taxpayer);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "12345678901234",       // 14 位
            "1234567890123456",     // 16 位
            "12345678901234A",      // 含非数字
            "12345"                 // 位数不足
    })
    void invalidTaxpayerIdentifyNoIsRejected(String code) {
        assertFalse(validate(code).isEmpty());
    }

    @Test
    void fifteenDigitsIsAccepted() {
        Set<ConstraintViolation<Taxpayer>> violations = validate("123456789012345");
        assertTrue(violations.isEmpty(), () -> violations.toString());
    }

    @Test
    void eighteenCharUnifiedSocialCreditCodeIsAccepted() {
        // 兼容现有数据（例如 91330100MA2B3C4D5G），否则既有纳税人档案无法编辑保存
        Set<ConstraintViolation<Taxpayer>> violations = validate("91330100MA2B3C4D5G");
        assertTrue(violations.isEmpty(), () -> violations.toString());
    }

    @Test
    void blankOrNullIsRejected() {
        assertFalse(validate("").isEmpty());
        assertFalse(validate(null).isEmpty());
    }
}
