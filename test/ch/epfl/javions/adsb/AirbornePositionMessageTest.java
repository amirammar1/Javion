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
 * This class tests AirbornePositionMessage
 *
 * @author Paul Tercier (347407)
 */
class AirbornePositionMessageTest {
    String[] expectedResult = new String[]{
            "AirbornePositionMessage[timeStampNs=75898000, icaoAddress=IcaoAddress[string=495299]," +
                    " altitude=10546.08, parity=0, x=0.6867904663085938, y=0.7254638671875]",
            "AirbornePositionMessage[timeStampNs=116538700, icaoAddress=IcaoAddress[string=4241A9]," +
                    " altitude=1303.02, parity=0, x=0.702667236328125, y=0.7131423950195312]",
            "AirbornePositionMessage[timeStampNs=138560100, icaoAddress=IcaoAddress[string=4D2228]," +
                    " altitude=10972.800000000001, parity=1, x=0.6243515014648438, y=0.4921417236328125]",
            "AirbornePositionMessage[timeStampNs=208135700, icaoAddress=IcaoAddress[string=4D029F]," +
                    " altitude=4244.34, parity=0, x=0.747222900390625, y=0.7342300415039062]",
            "AirbornePositionMessage[timeStampNs=233069800, icaoAddress=IcaoAddress[string=3C6481]," +
                    " altitude=10370.82, parity=0, x=0.8674850463867188, y=0.7413406372070312]"};

    @Test
    void AirbornePositionMessageTestNullExceptionIcaoAddress() {
        assertThrows(NullPointerException.class, () ->
                new AirbornePositionMessage(100, null, 1200, 1, 0.5, 0.5));
    }

    @Test
    void AirbornePositionMessageTestIllegalArgumentExceptionTimeStamp() {
        assertThrows(IllegalArgumentException.class, () -> new AirbornePositionMessage(
                -1, new IcaoAddress("4D2228"), 1200, 1, 0.5, 0.5));
    }

    @Test
    void AirbornePositionMessageTestIllegalArgumentExceptionParity() {
        assertThrows(IllegalArgumentException.class, () -> new AirbornePositionMessage(100,
                new IcaoAddress("4D2228"), 1200, -1, 0.5, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new AirbornePositionMessage(100,
                new IcaoAddress("4D2228"), 1200, 2, 0.5, 0.5));
    }

    @Test
    void AirbornePositionMessageTestIllegalArgumentExceptionBoth() {
        assertThrows(IllegalArgumentException.class, () -> new AirbornePositionMessage(-10000,
                new IcaoAddress("4D2228"), 1200, 2, 0.5, 0.5));
    }

    @Test
    void AirbornePositionMessageTestNoException() {
        assertDoesNotThrow(() -> new AirbornePositionMessage(100,
                new IcaoAddress("4D2228"), 1200, 1, 0.5, 0.5));
    }

    @Test
    void AirbornePositionMessageTestOfSimple() {
        AirbornePositionMessage expectedAirbornePositionMessage = new AirbornePositionMessage(75898000,
                new IcaoAddress("495299"), 10546.08, 0, 0.6867904663085938, 0.7254638671875);
//        Extracted data : RawMessage[timeStampNs=75898000, bytes=8D49529958B302E6E15FA352306B]
        RawMessage rawMessage = new RawMessage(75898000,
                ByteString.ofHexadecimalString("8D49529958B302E6E15FA352306B"));
        AirbornePositionMessage resultAirbornePositionMessage = AirbornePositionMessage.of(rawMessage);

        assertEquals(expectedAirbornePositionMessage.timeStampNs(), resultAirbornePositionMessage.timeStampNs());
        assertEquals(expectedAirbornePositionMessage.icaoAddress(), resultAirbornePositionMessage.icaoAddress());
        assertEquals(expectedAirbornePositionMessage.parity(), resultAirbornePositionMessage.parity());
        assertEquals(expectedAirbornePositionMessage.x(), resultAirbornePositionMessage.x());
        assertEquals(expectedAirbornePositionMessage.y(), resultAirbornePositionMessage.y());
        assertEquals(expectedAirbornePositionMessage.altitude(), resultAirbornePositionMessage.altitude());
    }

    @Test
    void AirbornePositionMessageTestOfAllDataGiven() {
        try (InputStream stream = new FileInputStream("resources/samples_20230304_1442.bin")) {
            AdsbDemodulator d = new AdsbDemodulator(stream);
            RawMessage rawMessage;
            int i = 0;
            while ((rawMessage = d.nextMessage()) != null && i < 5) {
                if ((rawMessage.typeCode() >= 9 && rawMessage.typeCode() <= 18 ||
                        rawMessage.typeCode() >= 20 && rawMessage.typeCode() <= 22)) {
                    assertEquals(expectedResult[i], Objects.requireNonNull(AirbornePositionMessage.of(rawMessage)).toString());
                    i++;
                }
            }
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }

    @Test
    void AirbornePositionMessageTestOfCount() {
        try (InputStream stream = new FileInputStream("resources/samples_20230304_1442.bin")) {
            //Data found on this Ed post : https://edstem.org/eu/courses/237/discussion/26949
            int expectedCount = 137;
            AdsbDemodulator d = new AdsbDemodulator(stream);
            int count = 0;
            RawMessage rawMessage;
            while ((rawMessage = d.nextMessage()) != null) {
                if (AirbornePositionMessage.of(rawMessage) != null && (rawMessage.typeCode() >= 9 && rawMessage.typeCode() <= 18 ||
                        rawMessage.typeCode() >= 20 && rawMessage.typeCode() <= 22))
                    count++;

            }
            assertEquals(expectedCount, count);
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }
    @Test
            void AibornPositionMessageRTLTest(){
        RawMessage rawMessage = new RawMessage(0,
                ByteString.ofHexadecimalString("8d49530b58b3330bbf7d4dcc2839"));

        AirbornePositionMessage resultAirbornePositionMessage = AirbornePositionMessage.of(rawMessage);

        System.out.println(resultAirbornePositionMessage);

    }

}