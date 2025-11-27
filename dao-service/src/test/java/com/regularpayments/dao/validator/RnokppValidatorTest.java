package com.regularpayments.dao.validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RnokppValidator
 */
class RnokppValidatorTest {

    private RnokppValidator validator;

    @BeforeEach
    void setUp() {
        validator = new RnokppValidator();
    }

    @Test
    void testIsValid_ValidRnokpp() {
        // Valid 10-digit RNOKPP
        assertTrue(validator.isValid("1234567890"));
        assertTrue(validator.isValid("0000000000"));
        assertTrue(validator.isValid("9999999999"));
    }

    @Test
    void testIsValid_ValidRnokppWithSpaces() {
        // Valid RNOKPP with leading/trailing spaces (should be trimmed)
        assertTrue(validator.isValid("  1234567890  "));
        assertTrue(validator.isValid(" 1234567890"));
        assertTrue(validator.isValid("1234567890 "));
    }

    @Test
    void testIsValid_NullRnokpp() {
        assertFalse(validator.isValid(null));
    }

    @Test
    void testIsValid_EmptyRnokpp() {
        assertFalse(validator.isValid(""));
        assertFalse(validator.isValid("   "));
    }

    @Test
    void testIsValid_InvalidLength_TooShort() {
        assertFalse(validator.isValid("123456789")); // 9 digits
        assertFalse(validator.isValid("12345")); // 5 digits
        assertFalse(validator.isValid("1")); // 1 digit
    }

    @Test
    void testIsValid_InvalidLength_TooLong() {
        assertFalse(validator.isValid("12345678901")); // 11 digits
        assertFalse(validator.isValid("123456789012345")); // 15 digits
    }

    @Test
    void testIsValid_ContainsNonDigits() {
        assertFalse(validator.isValid("123456789a")); // Contains letter
        assertFalse(validator.isValid("12345-6789")); // Contains hyphen
        assertFalse(validator.isValid("1234 567890")); // Contains space
        assertFalse(validator.isValid("abcdefghij")); // All letters
        assertFalse(validator.isValid("123.456.789")); // Contains dots
    }

    @Test
    void testValidate_ValidRnokpp_NoException() {
        // Should not throw exception for valid RNOKPP
        assertDoesNotThrow(() -> validator.validate("1234567890"));
        assertDoesNotThrow(() -> validator.validate("0000000000"));
    }

    @Test
    void testValidate_NullRnokpp_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(null)
        );
        assertTrue(exception.getMessage().contains("Invalid RNOKPP"));
    }

    @Test
    void testValidate_EmptyRnokpp_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate("")
        );
        assertTrue(exception.getMessage().contains("Invalid RNOKPP"));
    }

    @Test
    void testValidate_InvalidLength_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate("123456789") // 9 digits
        );
        assertTrue(exception.getMessage().contains("Invalid RNOKPP"));
    }

    @Test
    void testValidate_ContainsNonDigits_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate("123456789a")
        );
        assertTrue(exception.getMessage().contains("Invalid RNOKPP"));
    }
}
