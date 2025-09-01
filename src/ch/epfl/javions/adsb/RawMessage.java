package ch.epfl.javions.adsb;

import ch.epfl.javions.Bits;
import ch.epfl.javions.ByteString;
import ch.epfl.javions.Crc24;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.aircraft.IcaoAddress;

/**
 * RawMessage
 *
 * @param timeStampNs (long)
 * @param bytes       (ByteString)
 * @author Amir Ammar (361110)
 * @Since Step 4
 */
public record RawMessage(long timeStampNs, ByteString bytes) {
    //This constant represent the length of the rawMessage
    public final static int LENGTH = 14;
    private static final int EXPECTED_DF_RAW_MESSAGE = 17;
    private static final int TYPE_CODE_START_POSITION = 51;
    private static final int TYPE_CODE_LENGTH = 5;

    private static final int START_PAYLOAD = 4;
    private static final int END_PAYLOAD = 10;


    private static final int START_DF = 0;
    private static final int END_DF = 8;

    private static final int START_DF_POSITION = 3;
    private static final Crc24 crc24 = new Crc24(Crc24.GENERATOR);

    /**
     * Compact constructor
     *
     * @param timeStampNs (long)
     * @param bytes       (ByteString)
     */
    public RawMessage {
        Preconditions.checkArgument(timeStampNs >= 0 && bytes.size() == LENGTH);
    }

    /**
     * The method that returns ADS-B message or null if CSC24 of bytes is not equal to 0
     *
     * @param timeStampNs (long)
     * @param bytes       (byte[])
     * @return RawMessage
     */
    public static RawMessage of(long timeStampNs, byte[] bytes) {
        if (crc24.crc(bytes) != 0) return null;
        return new RawMessage(timeStampNs, new ByteString(bytes));
    }

    /**
     * The method that returns the length of the table of bytes if the DF is 17 and return 0 else
     *
     * @param byte0 (byte)
     * @return length of the table (int)
     */
    public static int size(byte byte0) {
        if ((Bits.extractUInt(byte0, START_DF, END_DF) >>> START_DF_POSITION) == EXPECTED_DF_RAW_MESSAGE) return LENGTH;
        return 0;
    }

    /**
     * The method that returns the type code of the ME
     *
     * @param payload (long)
     * @return int
     */
    public static int typeCode(long payload) {
        return Bits.extractUInt(payload, TYPE_CODE_START_POSITION, TYPE_CODE_LENGTH);
    }

    /**
     * The method that returns the type code of the ME without parameter
     *
     * @return int
     */
    public int typeCode() {
        return typeCode(payload());
    }

    /**
     * The method that returns the message format ( the DF)
     *
     * @return DF (int)
     */
    public int downLinkFormat() {
        // DF is stored in byte of index 0
        return (bytes.byteAt(0) >>> START_DF_POSITION);
    }

    /**
     * The method that returns the icaoAdress of the message
     *
     * @return IcaoAddress
     */
    public IcaoAddress icaoAddress() {
        //index of icaoAddress in ByteString are from 1 (included) to 3 (included)
        return new IcaoAddress(new ByteString(new byte[]{
                (byte) bytes.byteAt(1),
                (byte) bytes.byteAt(2),
                (byte) bytes.byteAt(3)}).toString());
    }

    /**
     * The method that returns the ME of the message
     *
     * @return long
     */
    public long payload() {
        return bytes.bytesInRange(START_PAYLOAD, END_PAYLOAD + 1);
    }

}