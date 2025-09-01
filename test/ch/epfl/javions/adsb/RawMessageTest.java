package ch.epfl.javions.adsb;

import ch.epfl.javions.ByteString;
import ch.epfl.javions.aircraft.IcaoAddress;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


/**
 * This class test the rawMessage
 *
 * @author Paul Tercier (347407)
 * @author Amir Ammar (361110)
 */
class RawMessageTest {

    byte[][] valid_bytes = new byte[][]{{-115, 77, 2, -97, -103, 20, -32, -101, -72, 36, 5, 103, -63, -42},
            {-113, 1, 2, 76, -103, 37, 111, 31, 120, 4, -116, 41, 13, 45},
            {-115, 75, 23, -27, -103, 12, -74, 16, 104, 64, 12, -35, 9, -39},
            {-115, 60, 100, -127, 88, -81, -110, -9, 35, -68, 39, 94, -58, -110},
            {-115, 73, 82, -103, -103, 21, 118, -100, -16, 32, -119, -37, 105, -79},
            {-115, 77, 34, 40, -103, 9, 69, 31, 16, 4, -116, 56, 52, 59},
            {-115, 75, 41, 100, -22, 35, 72, 96, 1, 92, 0, -122, 65, 113},
            {-115, 75, 25, 0, -103, 13, -60, -114, 56, 4, -123, 32, 56, 102},
            {-115, 66, 65, -87, -103, 8, 109, 13, -48, -124, 12, -37, -84, -90},
            {-115, 75, 26, 0, 88, 51, 118, 57, 53, 91, 119, -125, 92, -65},
            {-115, 75, 26, 0, -103, 12, -39, -106, 8, 72, 10, 47, -42, -39},
            {-115, 66, 65, -87, -22, 17, -88, -104, 1, 28, 8, -78, 28, 1},
            {-115, 75, 26, 0, -8, 33, 0, 2, 0, 75, -72, -73, -32, 45},
            {-115, 57, -45, 0, -22, 74, 88, 103, -91, 60, 8, -99, 90, 117},
            {-115, 60, 100, -127, -103, 8, -26, 46, -16, 4, -117, 12, -109, -79},
            {-115, 75, -51, -23, -103, 21, -123, 25, 48, 4, -117, 34, -49, -86},
            {-115, 77, 2, -97, -8, 19, 32, 6, 0, 90, -72, -47, 21, -71},
            {-115, 77, 2, -97, -22, 25, 120, 102, 123, 95, 4, 34, 2, -50},
            {-115, 73, 82, -103, -22, 68, 120, 96, 1, 95, -120, 41, -72, 49}};

    @Test
    void of() {

    }

    @Test
    void size() {
        byte[] test = new byte[]{75, 97, 115, -97, 36, 84, 110};
        assertEquals(RawMessage.size((byte) -115), RawMessage.LENGTH);
        for (byte b : test) {
            assertEquals(RawMessage.size(b), 0);
        }
    }

    @Test
    void typeCode() {
        byte[] bytes = new byte[]{-115, 75, 26, 0, -22, 13, -56, -98, -113, 124, 8, 87, -43, -11};
        ByteString byteString = new ByteString(bytes);
        RawMessage rawMessage = new RawMessage(0, new ByteString(bytes));
        assertEquals(byteString.bytesInRange(4, 5) >> 3, rawMessage.typeCode());
    }

    @Test
    void downLinkFormat() {
        byte[] bytes = new byte[]{-115, 75, 26, 0, -22, 13, -56, -98, -113, 124, 8, 87, -43, -11};
        ByteString byteString = new ByteString(bytes);
        RawMessage rawMessage = new RawMessage(0, new ByteString(bytes));
        assertEquals(byteString.bytesInRange(0, 1) >> 3, rawMessage.downLinkFormat());
    }

    @Test
    void icaoAddress() {
        byte[] expectedBytes = new byte[]{75, 26, 0};
        byte[] bytes = new byte[]{-115, 75, 26, 0, -22, 13, -56, -98, -113, 124, 8, 87, -43, -11};
        ByteString byteStringExpected = new ByteString(expectedBytes);
        RawMessage rawMessage = new RawMessage(0, new ByteString(bytes));
        IcaoAddress result = rawMessage.icaoAddress();
        assertEquals(new IcaoAddress(byteStringExpected.toString()), result);
    }

    @Test
    void payload() {
        byte[] expectedBytes = new byte[]{-22, 13, -56, -98, -113, 124, 8};
        byte[] bytes = new byte[]{-115, 75, 26, 0, -22, 13, -56, -98, -113, 124, 8, 87, -43, -11};
        ByteString byteString = new ByteString(bytes);
        RawMessage rawMessage = new RawMessage(0, byteString);
        long result = rawMessage.payload();
        assertEquals(byteString.bytesInRange(4, 11), result);
    }
}
