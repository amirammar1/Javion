package ch.epfl.javions.aircraft;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test class for AircraftDescription
 *
 * @author Paul Tercier (347407)
 */
class AircraftDescriptionTest {

    /**
     * We used this site  <a href="https://onlinestringtools.com/generate-string-from-regex">Generate string from regex</a>
     * in order to create valid String
     */
    @Test
    void stringNoException() {
        assertDoesNotThrow(() -> new AircraftDescription("T6E"));
        assertDoesNotThrow(() -> new AircraftDescription("P3J"));
        assertDoesNotThrow(() -> new AircraftDescription("B2P"));
        assertDoesNotThrow(() -> new AircraftDescription("P2-"));
        assertDoesNotThrow(() -> new AircraftDescription("A6-"));
        assertDoesNotThrow(() -> new AircraftDescription("B6P"));
        assertDoesNotThrow(() -> new AircraftDescription("D2P"));
        assertDoesNotThrow(() -> new AircraftDescription("D3T"));
        assertDoesNotThrow(() -> new AircraftDescription("D0P"));
        assertDoesNotThrow(() -> new AircraftDescription("L0J"));
    }

    /**
     * Test with valid characters but 4 characters
     */
    @Test
    void stringExceptionSizeBigger() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftDescription("T2TJ"));
    }

    /**
     * Test with valid characters but only 2 characters
     */
    @Test
    void stringExceptionSizeSmaller() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftDescription("T3"));
    }

    /**
     * Test with invalid character but the right size 4
     */
    @Test
    void stringExceptionIllegalChar() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftDescription("$AF"));
    }

    /**
     * Test with empty string
     */
    @Test
    void stringExceptionLegalEmpty() {
        assertDoesNotThrow(() -> new AircraftDescription(""));
    }
}