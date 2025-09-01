package ch.epfl.javions.aircraft;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test class for IcaoAdress
 *
 * @author Paul Tercier (347407)
 */
class IcaoAddressTest {

    /**
     * We used this site <a href="https://onlinestringtools.com/generate-string-from-regex">Generate string from regex</a>
     * in order to create valid String
     */
    @Test
    void stringExceptionLegalTest() {
        assertDoesNotThrow(() -> new IcaoAddress("F7E8AF"));
        assertDoesNotThrow(() -> new IcaoAddress("DC1FCA"));
        assertDoesNotThrow(() -> new IcaoAddress("B5DE30"));
        assertDoesNotThrow(() -> new IcaoAddress("2D7F9C"));
        assertDoesNotThrow(() -> new IcaoAddress("9A1F03"));
        assertDoesNotThrow(() -> new IcaoAddress("5B72B5"));
        assertDoesNotThrow(() -> new IcaoAddress("3D5E8A"));
        assertDoesNotThrow(() -> new IcaoAddress("2D4104"));
        assertDoesNotThrow(() -> new IcaoAddress("241ACD"));
        assertDoesNotThrow(() -> new IcaoAddress("E278DB"));
    }

    /**
     * Test with valid characters but 7 characters
     */
    @Test
    void stringExceptionIllegalSizeBigger() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoAddress("F17E8AF"));
    }

    /**
     * Test with valid characters but only 5 characters
     */
    @Test
    void stringExceptionSizeSmaller() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoAddress("F1EAF"));
    }

    /**
     * Test with invalid characters but the right size 6
     */
    @Test
    void stringExceptionIllegalChar() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoAddress("FO7E8AF"));
    }

    /**
     * Test with empty string
     */
    @Test
    void stringExceptionIllegalEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoAddress(""));
    }
}