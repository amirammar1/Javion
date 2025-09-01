package ch.epfl.javions.aircraft;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.Objects;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for AircraftDatabase
 *
 * @author Paul Tercier (347407)
 */
class AircraftDatabaseTest {
    /**
     * Test the method get
     */
    @Test
    void getStandardCase() throws IOException {
        String path = Objects.requireNonNull(getClass().getResource("/aircraft.zip")).getFile();
        path = URLDecoder.decode(path, UTF_8);
        AircraftDatabase aircraftDatabase = new AircraftDatabase(path);
        IcaoAddress icaoAddress = new IcaoAddress("009214");
        AircraftData aircraftDataResult = aircraftDatabase.get(icaoAddress);

        AircraftData aircraftDataExpected = new AircraftData(
                new AircraftRegistration("ZS-GVJ"),
                new AircraftTypeDesignator("SF25"),
                "SCHEIBE SF-25 Falke",
                new AircraftDescription("L1P"),
                WakeTurbulenceCategory.of("L"));

        assertEquals(aircraftDataResult, aircraftDataExpected);
    }

    /**
     * Test the method get with empty model and a "-" for the WakeTurbulenceCategory
     */
    @Test
    void getEmptyInfo() throws IOException {
        String path = Objects.requireNonNull(getClass().getResource("/aircraft.zip")).getFile();
        path = URLDecoder.decode(path, UTF_8);
        AircraftDatabase aircraftDatabase = new AircraftDatabase(path);
        IcaoAddress icaoAddress = new IcaoAddress("399014");
        AircraftData aircraftDataResult = aircraftDatabase.get(icaoAddress);
        AircraftData aircraftDataExpected = new AircraftData(
                new AircraftRegistration("F-HEAU"),
                new AircraftTypeDesignator("BALL"),
                "",
                new AircraftDescription("B0-"),
                WakeTurbulenceCategory.of("-"));
        assertEquals(aircraftDataResult, aircraftDataExpected);
    }

    /**
     * Test the method get with no fileName
     */
    @Test
    void getEmptyFileName() {

        IcaoAddress icaoAddress = new IcaoAddress("399014");
        assertThrows(NullPointerException.class, () -> {
            AircraftDatabase aircraftDatabase = new AircraftDatabase("");
            aircraftDatabase.get(icaoAddress);
        });
    }

    @Test
    void AircraftDatabaseWorksOnFoundIcaoAddress() throws IOException {
        String path = Objects.requireNonNull(getClass().getResource("/aircraft.zip")).getFile();
        path = URLDecoder.decode(path, UTF_8);
        AircraftDatabase aircraftDatabase = new AircraftDatabase(path);
        AircraftData expected = new AircraftData(
                new AircraftRegistration("HB-JDC"),
                new AircraftTypeDesignator("A20N"),
                "AIRBUS A-320neo",
                new AircraftDescription("L2J"),
                WakeTurbulenceCategory.MEDIUM
        );
        assertEquals(aircraftDatabase.get(new IcaoAddress("4B1814")), expected);
    }

    @Test
    void AircraftDatabaseWorksOnFoundFirstElementOfFile() throws IOException {
        String path = Objects.requireNonNull(getClass().getResource("/aircraft.zip")).getFile();
        path = URLDecoder.decode(path, UTF_8);
        AircraftDatabase aircraftDatabase = new AircraftDatabase(path);
        AircraftData expected = new AircraftData(
                new AircraftRegistration("Z-RGM"),
                new AircraftTypeDesignator("B772"),
                "BOEING 777-200",
                new AircraftDescription("L2J"),
                WakeTurbulenceCategory.HEAVY
        );
        assertEquals(aircraftDatabase.get(new IcaoAddress("004014")), expected);
    }

    @Test
    void AircraftDatabaseWorksOnFoundLastElementOfFile() throws IOException {
        String path = Objects.requireNonNull(getClass().getResource("/aircraft.zip")).getFile();
        path = URLDecoder.decode(path, UTF_8);
        AircraftDatabase aircraftDatabase = new AircraftDatabase(path);
        AircraftData expected = new AircraftData(
                new AircraftRegistration("ZP-BMF"),
                new AircraftTypeDesignator("BE20"),
                "BEECH 200 Super King Air",
                new AircraftDescription("L2T"),
                WakeTurbulenceCategory.MEDIUM
        );
        assertEquals(aircraftDatabase.get(new IcaoAddress("E88014")), expected);
    }

    @Test
    void AircraftDatabaseNotFoundReturnNull() throws IOException {
        String path = Objects.requireNonNull(getClass().getResource("/aircraft.zip")).getFile();
        path = URLDecoder.decode(path, UTF_8);
        AircraftDatabase aircraftDatabase = new AircraftDatabase(path);
        assertNull(aircraftDatabase.get(new IcaoAddress("4B1514")));
    }

    /**
     * Test the method get with no corresponding IcaoAddress
     * (there isn't any 000000 IcaoAddress in the 14.csv)
     * We expect a null result
     */
    @Test
    void getNoCorrespondingLine() throws IOException {
        String path = Objects.requireNonNull(getClass().getResource("/aircraft.zip")).getFile();
        path = URLDecoder.decode(path, UTF_8);
        AircraftDatabase aircraftDatabase = new AircraftDatabase(path);
        IcaoAddress icaoAddressNotAvailable = new IcaoAddress("000000");
        AircraftData resultAircraftData = aircraftDatabase.get(icaoAddressNotAvailable);
        assertNull(resultAircraftData);
    }
}