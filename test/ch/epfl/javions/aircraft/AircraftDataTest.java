package ch.epfl.javions.aircraft;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test class for AircraftDatabase
 *
 * @author Paul Tercier (347407)
 */
class AircraftDataTest {
    /**
     * Test with 5 valid parameters
     */
    @Test
    void noNullPointerException() {
        assertDoesNotThrow(() -> new AircraftData(
                new AircraftRegistration("HB-JDC"),
                new AircraftTypeDesignator("A20N"),
                "AIRBUS A-320neo",
                new AircraftDescription("L2J"),
                WakeTurbulenceCategory.MEDIUM));
    }

    /**
     * Test with a null registration and 4 valid parameters
     */
    @Test
    void registrationNullPointerException() {
        assertThrows(NullPointerException.class, () -> new AircraftData(
                null,
                new AircraftTypeDesignator("A20N"),
                "AIRBUS A-320neo",
                new AircraftDescription("L2J"),
                WakeTurbulenceCategory.MEDIUM));
    }

    /**
     * Test with a null typeDesignator and 4 valid parameters
     */
    @Test
    void typeDesignatorNullPointerException() {
        assertThrows(NullPointerException.class, () -> new AircraftData(
                new AircraftRegistration("HB-JDC"),
                null,
                "AIRBUS A-320neo",
                new AircraftDescription("L2J"),
                WakeTurbulenceCategory.MEDIUM));
    }

    /**
     * Test with a null model and 4 valid parameters
     */
    @Test
    void modelNullPointerException() {
        assertThrows(NullPointerException.class, () -> new AircraftData(
                new AircraftRegistration("HB-JDC"),
                new AircraftTypeDesignator("A20N"),
                null,
                new AircraftDescription("L2J"),
                WakeTurbulenceCategory.MEDIUM));
    }

    /**
     * Test with a null description and 4 valid parameters
     */
    @Test
    void descriptionNullPointerException() {
        assertThrows(NullPointerException.class, () -> new AircraftData(
                new AircraftRegistration("HB-JDC"),
                new AircraftTypeDesignator("A20N"),
                "AIRBUS A-320neo",
                null,
                WakeTurbulenceCategory.MEDIUM));
    }

    /**
     * Test with a null wakeTurbulenceCategory and 4 valid parameters
     */
    @Test
    void wakeTurbulenceCategoryNullPointerException() {
        assertThrows(NullPointerException.class, () -> new AircraftData(
                new AircraftRegistration("HB-JDC"),
                new AircraftTypeDesignator("A20N"),
                "B737-800",
                new AircraftDescription("L2J"),
                null));
    }
}