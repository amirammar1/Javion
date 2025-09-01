package ch.epfl.javions.aircraft;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;


/**
 * Test class for AircraftRegistration
 *
 * @author Paul Tercier (347407)
 */
class AircraftRegistrationTest {

    /**
     * We used the aircraft.zip to find examples of valid registration
     */
    @Test
    void stringExceptionLegalTest() {
        assertDoesNotThrow(() -> new AircraftRegistration("HB-JDC"));
        assertDoesNotThrow(() -> new AircraftRegistration("C9-MEH"));
        assertDoesNotThrow(() -> new AircraftRegistration("ZS-GVJ"));
        assertDoesNotThrow(() -> new AircraftRegistration("ZS-ISP"));
        assertDoesNotThrow(() -> new AircraftRegistration("GND"));
        assertDoesNotThrow(() -> new AircraftRegistration("D-AIHT"));
        assertDoesNotThrow(() -> new AircraftRegistration("PH-1TQ"));
        assertDoesNotThrow(() -> new AircraftRegistration("RDPL-34174"));
        assertDoesNotThrow(() -> new AircraftRegistration("KD712"));
        assertDoesNotThrow(() -> new AircraftRegistration("N9382W"));
    }

    /**
     * Test with invalid characters but the right size 6
     */
    @Test
    void stringExceptionIllegalChar() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftRegistration("HB$JDC"));
    }

    /**
     * Test with empty string
     */
    @Test
    void stringExceptionIllegalEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftRegistration(""));
    }
}