package com.regularpayments.dao.validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for EdrpouValidator
 */
class EdrpouValidatorTest {

    private EdrpouValidator validator;

    @BeforeEach
    void setUp() {
        validator = new EdrpouValidator();
    }

    @Test
    void testIsValid_ValidEdrpou() {
        // Valid 8-digit EDRPOU
        assertTrue(validator.isValid("12345678"));
        assertTrue(validator.isValid("00000000"));
        assertTrue(validator.isValid("99999999"));
    }

    @Test
    void testIsValid_ValidEdrpouWithSpaces() {
        // Valid EDRPOU with leading/trailing spaces (should be trimmed)
        assertTrue(validator.isValid("  12345678  "));
        assertTrue(validator.isValid(" 12345678"));
        assertTrue(validator.isValid("12345678 "));
    }

    @Test
    void testIsValid_NullEdrpou() {
        assertFalse(validator.isValid(null));
    }

    @Test
    void testIsValid_EmptyEdrpou() {
        assertFalse(validator.isValid(""));
        assertFalse(validator.isValid("   "));
    }

    @Test
    void testIsValid_InvalidLength_TooShort() {
        assertFalse(validator.isValid("1234567")); // 7 digits
        assertFalse(validator.isValid("12345")); // 5 digits
        assertFalse(validator.isValid("1")); // 1 digit
    }

    @Test
    void testIsValid_InvalidLength_TooLong() {
        assertFalse(validator.isValid("123456789")); // 9 digits
        assertFalse(validator.isValid("1234567890")); // 10 digits
        assertFalse(validator.isValid("12345678901234")); // 14 digits
    }

    @Test
    void testIsValid_ContainsNonDigits() {
        assertFalse(validator.isValid("1234567a")); // Contains letter
        assertFalse(validator.isValid("1234-567")); // Contains hyphen
        assertFalse(validator.isValid("1234 5678")); // Contains space
        assertFalse(validator.isValid("abcdefgh")); // All letters
        assertFalse(validator.isValid("123.4567")); // Contains dot
    }

    @Test
    void testValidate_ValidEdrpou_NoException() {
        // Should not throw exception for valid EDRPOU
        assertDoesNotThrow(() -> validator.validate("12345678"));
        assertDoesNotThrow(() -> validator.validate("00000000"));
    }

    @Test
    void testValidate_NullEdrpou_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(null)
        );
        assertTrue(exception.getMessage().contains("Invalid EDRPOU"));
    }

    @Test
    void testValidate_EmptyEdrpou_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate("")
        );
        assertTrue(exception.getMessage().contains("Invalid EDRPOU"));
    }

    @Test
    void testValidate_InvalidLength_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate("1234567") // 7 digits
        );
        assertTrue(exception.getMessage().contains("Invalid EDRPOU"));
    }

    @Test
    void testValidate_ContainsNonDigits_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate("1234567a")
        );
        assertTrue(exception.getMessage().contains("Invalid EDRPOU"));
    }
}
