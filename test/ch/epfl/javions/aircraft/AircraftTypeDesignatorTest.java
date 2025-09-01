package ch.epfl.javions.aircraft;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test class for AircraftTypeDesignator
 *
 * @author Paul Tercier (347407)
 */
class AircraftTypeDesignatorTest {

    /**
     * We used this site  <a href="https://onlinestringtools.com/generate-string-from-regex">Generate string from regex</a>
     * in order to create valid String
     */
    @Test
    void stringNoException() {
        assertDoesNotThrow(() -> new AircraftTypeDesignator("8UJX"));
        assertDoesNotThrow(() -> new AircraftTypeDesignator("G9LL"));
        assertDoesNotThrow(() -> new AircraftTypeDesignator("QW1Z"));
        assertDoesNotThrow(() -> new AircraftTypeDesignator("JT"));
        assertDoesNotThrow(() -> new AircraftTypeDesignator("KXA"));
        assertDoesNotThrow(() -> new AircraftTypeDesignator("2IY"));
        assertDoesNotThrow(() -> new AircraftTypeDesignator("9C"));
        assertDoesNotThrow(() -> new AircraftTypeDesignator("2BMP"));
        assertDoesNotThrow(() -> new AircraftTypeDesignator("TVT5"));
        assertDoesNotThrow(() -> new AircraftTypeDesignator("6P1"));
    }

    /**
     * Test with valid characters but 5 characters
     */
    @Test
    void stringExceptionSizeBigger() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftTypeDesignator("TVT55"));
    }

    /**
     * Test with valid characters but only 1 characters
     */
    @Test
    void stringExceptionSizeSmaller() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftTypeDesignator("T"));
    }

    /**
     * Test with invalid character but the right size 4
     */
    @Test
    void stringExceptionIllegalChar() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftTypeDesignator("$8AF"));
    }

    /**
     * Test with empty string
     */
    @Test
    void stringExceptionLegalEmpty() {
        assertDoesNotThrow(() -> new AircraftTypeDesignator(""));
    }
}
