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
 * This class tests AirborneVelocityMessage
 *
 * @author Paul Tercier (347407)
 */
class AirborneVelocityMessageTest {

    String[] expectedResult = new String[]{
            "AirborneVelocityMessage[timeStampNs=100775400, icaoAddress=IcaoAddress[string=39D300], speed=217.1759987875795, trackOrHeading=5.70700869631",
            "AirborneVelocityMessage[timeStampNs=146689300, icaoAddress=IcaoAddress[string=440237], speed=227.75426436901594, trackOrHeading=4.1068443167",
            "AirborneVelocityMessage[timeStampNs=208341000, icaoAddress=IcaoAddress[string=4D029F], speed=161.15254486753832, trackOrHeading=3.9337627224",
            "AirborneVelocityMessage[timeStampNs=210521800, icaoAddress=IcaoAddress[string=01024C], speed=228.01904908511267, trackOrHeading=5.3116551876",
            "AirborneVelocityMessage[timeStampNs=232125000, icaoAddress=IcaoAddress[string=4B17E5], speed=114.64264880353804, trackOrHeading=5.3352467024"};

    @Test
    void AirborneVelocityMessageNullPointerExceptionIcaoAddress() {
        assertThrows(NullPointerException.class, () -> new AirborneVelocityMessage(
                0, null, 100, 0));
    }

    @Test
    void AirborneVelocityMessageIllegalArgumentExceptionTimeStampNS() {
        assertThrows(IllegalArgumentException.class, () -> new AirborneVelocityMessage(
                -1, new IcaoAddress("495299"), 100, 0));
    }

    @Test
    void AirborneVelocityMessageIllegalArgumentExceptionspeed() {
        assertThrows(IllegalArgumentException.class, () -> new AirborneVelocityMessage(
                0, new IcaoAddress("495299"), -1, 0));
    }

    @Test
    void AirborneVelocityMessageIllegalArgumentExceptiontrackOrHeading() {
        assertThrows(IllegalArgumentException.class, () -> new AirborneVelocityMessage(
                0, new IcaoAddress("495299"), 100, -1));
    }

    @Test
    void AirborneVelocityMessageIllegalArgumentExceptionEveryProblems() {
        assertThrows(IllegalArgumentException.class, () -> new AirborneVelocityMessage(
                -1, new IcaoAddress("495299"), -1, -1));
    }

    @Test
    void AirborneVelocityMessageNoExceptions() {
        assertDoesNotThrow(() -> new AirborneVelocityMessage(
                0, new IcaoAddress("495299"), 100, 0));
    }

    /**
     * The idea behind this test is to create rawMessages that should return null
     */
    @Test
    void ofNullInvalidUnderType() {
        // Valid type code:
        // 8D39D300990CE72C70089058AD77
        // 10001101 001110011101001100000000 10011001000011001110011100101100011100000000100010010000 010110001010110101110111
        // (5+3)DF/CA     24 bits ICAO                            56 bits ME                                    CRC
        // Precise cut
        // 10001101 001110011101001100000000 100110 010 0  0  011 0011100111001011000111 00000000100 01 0010000 010110001010110101110111
        //                                  useless UT IC IFR NUC        UT depedant          VR    Res. dAlt
        // Invalid under type (0)
        // 10001101 001110011101001100000000 10011 000 1 0  001 1001110011100101100011 10000000010 00 10010000 010110001010110101110111
        // 10001101 001110011101001100000000 10011 110 1 0  001 1001110011100101100011 10000000010 00 10010000 010110001010110101110111
        // 10001101 001110011101001100000000 10011 111 1 0  001 1001110011100101100011 10000000010 00 10010000 010110001010110101110111
        // 10001101 001110011101001100000000 10011 101 1 0  001 1001110011100101100011 10000000010 00 10010000 010110001010110101110111
        // To Hex
        // 8D39D300988CE72C70089058AD77/8D39D3009E8CE72C70089058AD77/8D39D3009D8CE72C70089058AD77/8D39D3009F8CE72C70089058AD77

        RawMessage rawMessage = new RawMessage(0, ByteString.ofHexadecimalString("8D39D300988CE72C70089058AD77"));
        assertNull(AirborneVelocityMessage.of(rawMessage));
        rawMessage = new RawMessage(0, ByteString.ofHexadecimalString("8D39D3009E8CE72C70089058AD77"));
        assertNull(AirborneVelocityMessage.of(rawMessage));
        rawMessage = new RawMessage(0, ByteString.ofHexadecimalString("8D39D3009D8CE72C70089058AD77"));
        assertNull(AirborneVelocityMessage.of(rawMessage));
        rawMessage = new RawMessage(0, ByteString.ofHexadecimalString("8D39D3009F8CE72C70089058AD77"));
        assertNull(AirborneVelocityMessage.of(rawMessage));
    }

    @Test
    void ofBatch() {
        //Data from the Ed post: https://edstem.org/eu/courses/237/discussion/27409
        try (InputStream stream = new FileInputStream("resources/samples_20230304_1442.bin")) {
            AdsbDemodulator d = new AdsbDemodulator(stream);
            RawMessage rawMessage;
            int i = 0;
            while ((rawMessage = d.nextMessage()) != null && i < 5) {
                AirborneVelocityMessage airborneVelocityMessage = AirborneVelocityMessage.of(rawMessage);
                if (rawMessage.typeCode() == 19 && airborneVelocityMessage != null) {
                    assertEquals(expectedResult[i], Objects.requireNonNull(airborneVelocityMessage.toString().substring(0, 140)));
                    i++;
                }
            }
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }

    @Test
    void ofBatchCount() {
        try (InputStream stream = new FileInputStream("resources/samples_20230304_1442.bin")) {
            AdsbDemodulator d = new AdsbDemodulator(stream);
            int expectedCount = 147;
            RawMessage rawMessage;
            int i = 0;
            while ((rawMessage = d.nextMessage()) != null) {
                AirborneVelocityMessage airborneVelocityMessage = AirborneVelocityMessage.of(rawMessage);
                if (rawMessage.typeCode() == 19 && airborneVelocityMessage != null) {
                    i++;
                }
            }
            assertEquals(expectedCount, i);
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }
}