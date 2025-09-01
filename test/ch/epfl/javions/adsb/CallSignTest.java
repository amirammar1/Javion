package ch.epfl.javions.adsb;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test class for CallSign
 *
 * @author Paul Tercier (347407)
 */
class CallSignTest {
    /**
     * Test with empty string
     */
    @Test
    void stringEmptyString() {
        assertThrows(IllegalArgumentException.class, () -> new CallSign(null));
    }

    /**
     * Test with a valid string
     */
    @Test
    void stringGoodString() {
        assertDoesNotThrow(() -> new CallSign("2XT30JBX"));
    }
}