package ch.epfl.javions.adsb;

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Units;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CprDecoder
 *
 * @author Paul Tercier (347407)
 */
class CprDecoderTest {

    @Test
    void decodePositionIllegalArgument1() {
        assertThrows(IllegalArgumentException.class, () -> CprDecoder.decodePosition(0, 0, 0, 0, -1));
    }

    @Test
    void decodePositionIllegalArgument2() {
        assertThrows(IllegalArgumentException.class, () -> CprDecoder.decodePosition(0, 0, 0, 0, 2));
    }

    @Test
    void decodePositionNoIllegalArgument1() {
        assertDoesNotThrow(() -> CprDecoder.decodePosition(0, 0, 0, 0, 1));
    }

    @Test
    void decodePositionNoIllegalArgument2() {
        assertDoesNotThrow(() -> CprDecoder.decodePosition(0, 0, 0, 0, 0));
    }

    @Test
    void decodePositionReturnNull() {
        assertNull(CprDecoder.decodePosition(0, Units.convert(91, Units.Angle.DEGREE, Units.Angle.TURN), 0, 0, 0));
    }

    @Test
    void decodePositionReturnNotNull() {
        GeoPos geoPos = CprDecoder.decodePosition(
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN), 0);
        assertNotNull(geoPos);
    }

    @Test
    void decodePositionNullCompare() {
        GeoPos geoPos = CprDecoder.decodePosition(Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(84.5, Units.Angle.DEGREE, Units.Angle.TURN),
                0);
        assertNull(geoPos);
    }

    @Test
    void decodePositionExempleSimple() {
        var result = CprDecoder.decodePosition(
                Math.scalb(111600d, -17)
                , Math.scalb(94445d, -17)
                , Math.scalb(108865d, -17)
                , Math.scalb(77558d, -17)
                , 0);

        assert result != null;
        assertEquals("(7.476062346249819°, 46.323349038138986°)", result.toString());
    }

    @Test
    void LimitsTester() {
        GeoPos geoPos1 = CprDecoder.decodePosition(
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(88.5, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN), 0);
        assertNull(geoPos1);

        GeoPos geoPos2 = CprDecoder.decodePosition(
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(88.4, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
                Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN), 0);
        assertNotNull(geoPos2);
    }

//    @Test
//    void decodeBrutForce() {
//        double factor = 10;
//        for (int i = 0; i < 180 * factor; i++) {
//            System.out.println("(i) = " + (90 - i / factor));
//            GeoPos geoPos = CprDecoder.decodePosition(
//                    Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
//                    Units.convert((90 - i / factor), Units.Angle.DEGREE, Units.Angle.TURN),
//                    Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN),
//                    Units.convert(0, Units.Angle.DEGREE, Units.Angle.TURN), 0);
//            System.out.println("geoPos = " + geoPos);
//        }
//    }

    @Test
    void decodePositionJumpCoordinatesBug() {
//        Does not work with RawMessage[timeStampNs=1127252300, bytes=8D4D222860B985F8273FCA1B84EA]
//        RawMessage rawMessage = new RawMessage(1127252300, ByteString.ofHexadecimalString("8D4D222860B985F8273FCA1B84EA"));
//        AirbornePositionMessage airbornePositionMessage = AirbornePositionMessage.of(rawMessage);
//        System.out.println(airbornePositionMessage);
//        lastEvenMessage.x() = 0.64007568359375
//        lastEvenMessage.y() = 0.6192169189453125
//        lastOddMessage.x() = 0.6243515014648438
//        lastOddMessage.y() = 0.4921417236328125
//        apm.parity() = 0
//        lastEvenMessage.x() = 0.64007568359375
//        lastEvenMessage.y() = 0.6192169189453125
//        lastOddMessage.x() = 0.6245880126953125
//        lastOddMessage.y() = 0.49233245849609375
//        apm.parity() = 1
//        lastEvenMessage.x() = 0.6403121948242188
//        lastEvenMessage.y() = 0.6194076538085938
//        lastOddMessage.x() = 0.6245880126953125
//        lastOddMessage.y() = 0.49233245849609375
//        apm.parity() = 0


        String expectedPosition = "(5.621292097494006°, 45.715926848351955°)";


        GeoPos geoPosResult = CprDecoder.decodePosition(0.64007568359375, 0.6192169189453125,
                0.6245880126953125, 0.49233245849609375, 1);
        assert geoPosResult != null;
        assertEquals(expectedPosition, geoPosResult.toString());

    }
}