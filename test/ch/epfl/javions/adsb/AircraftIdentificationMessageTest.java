package ch.epfl.javions.adsb;

import ch.epfl.javions.ByteString;
import ch.epfl.javions.aircraft.IcaoAddress;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;


/**
 * This class tests AircraftIdentificationMessage
 *
 * @author Paul Tercier (347407)
 */
class AircraftIdentificationMessageTest {
    String[] expectedResult = new String[]{
            "AircraftIdentificationMessage[ timeStampNs=1499146900, icaoAddress=IcaoAddress[string=4D2228],category=163,callSign=CallSign[string=RYR7JD]]",
            "AircraftIdentificationMessage[ timeStampNs=2240535600, icaoAddress=IcaoAddress[string=01024C], category=163, callSign=CallSign[string=MSC3361]]",
            "AircraftIdentificationMessage[ timeStampNs=2698727800, icaoAddress=IcaoAddress[string=495299], category=163, callSign=CallSign[string=TAP931]]",
            "AircraftIdentificationMessage[ timeStampNs=3215880100, icaoAddress=IcaoAddress[string=A4F239], category=165, callSign=CallSign[string=DAL153]]",
            "AircraftIdentificationMessage[ timeStampNs=4103219900, icaoAddress=IcaoAddress[string=4B2964], category=161, callSign=CallSign[string=HBPRO]]"};


    @Test
    void AircraftIdentificationMessageTestNullExceptionIcaoAddress() {
        assertThrows(NullPointerException.class, () -> new AircraftIdentificationMessage(100,
                null, 163, new CallSign("RYR7JD")));
    }

    @Test
    void AircraftIdentificationMessageTestNullExceptionCallSign() {
        assertThrows(NullPointerException.class, () -> new AircraftIdentificationMessage(100,
                new IcaoAddress("4D2228"), 163, null));
    }

    @Test
    void AircraftIdentificationMessageTestNullExceptionBoth() {
        assertThrows(NullPointerException.class, () -> new AircraftIdentificationMessage(
                100, null, 163, null));
    }

    @Test
    void AircraftIdentificationMessageTestNoException() {
        assertDoesNotThrow(() -> new AircraftIdentificationMessage(
                0, new IcaoAddress("4D2228"), 163, new CallSign("RYR7JD")));
    }

    @Test
    void AircraftIdentificationMessageTestIllegalException() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftIdentificationMessage(
                -1, new IcaoAddress("4D2228"), 163, new CallSign("RYR7JD")));
    }

    /**
     * Consider this test as a test of the next tests
     * The expected result comes from this Ed post <a href="https://edstem.org/eu/courses/237/discussion/26985">...</a>
     */
    @Test
    void AircraftIdentificationMessageTestofCount() {
        try (InputStream stream = new FileInputStream("resources/samples_20230304_1442.bin")) {
            int expectedCount = 14;
            AdsbDemodulator d = new AdsbDemodulator(stream);
            int count = 0;
            RawMessage rawMessage;
            while ((rawMessage = d.nextMessage()) != null) {
                //This is the condition that we want to test
                if (1 <= rawMessage.typeCode() && rawMessage.typeCode() <= 4)
//                        System.out.println(rawMessage);
                    count++;

            }
            assertEquals(expectedCount, count);
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }

    /**
     * Data took from the intructions
     */
    @Test
    void AircraftIdentificationMessageTestofTestOneSample() {
        AircraftIdentificationMessage expectedAircraftIdentificationMessage =
                new AircraftIdentificationMessage(1499146900,
                        new IcaoAddress("4D2228"), 163, new CallSign("RYR7JD"));

        RawMessage rawMessage = new RawMessage(1499146900,
                ByteString.ofHexadecimalString("8D4D2228234994B7284820323B81"));

        AircraftIdentificationMessage aircraftIdentificationMessage = AircraftIdentificationMessage.of(rawMessage);

        assertNotNull(aircraftIdentificationMessage);
        assertEquals(expectedAircraftIdentificationMessage.timeStampNs(), aircraftIdentificationMessage.timeStampNs());
        assertEquals(expectedAircraftIdentificationMessage.icaoAddress(), aircraftIdentificationMessage.icaoAddress());
        assertEquals(expectedAircraftIdentificationMessage.category(), aircraftIdentificationMessage.category());
        assertEquals(expectedAircraftIdentificationMessage.callSign(), aircraftIdentificationMessage.callSign());
    }

    @Test
    void AircraftIdentificationMessageTestofTestTimeStampComp() {
        try (InputStream stream = new FileInputStream("resources/samples_20230304_1442.bin")) {
            AdsbDemodulator d = new AdsbDemodulator(stream);
            for (int i = 0; i < 5; i++) {
                RawMessage rawMessage = d.nextMessage();
                assert rawMessage != null;
                if (1 <= rawMessage.typeCode() && rawMessage.typeCode() <= 4)
                    assertEquals(expectedResult[i], Objects.requireNonNull(AircraftIdentificationMessage.of(rawMessage)).toString());

            }
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }
}