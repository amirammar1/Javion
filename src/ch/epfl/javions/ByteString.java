package ch.epfl.javions;

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Objects;

/**
 * This class represents a sequence of bytes and provides methods to manipulate and convert them.
 *
 * @author Amir Ammar (361110)
 * @Since Step 1
 */
public final class ByteString {
    //Initialisation of constants
    private static final int MASK_ONE_BYTE = 0xFF;
    private static final int HEX_STRING_CONDITION_SIZE = 2;
    private static final HexFormat HEX_FORMAT = HexFormat.of().withUpperCase();

    //Instantiation of the private attribute for the class
    private final byte[] bytes;

    /**
     * The constructor for the ByteString class
     *
     * @param bytes (byte[])
     */
    public ByteString(byte[] bytes) {
        this.bytes = bytes.clone();
    }

    /**
     * The method that creates and returns a new ByteString
     *
     * @param hexString (String)
     * @return byteString (ByteString)
     * @throws IllegalArgumentException iff hexString mod 2 is not equals to 0
     * @throws NumberFormatException    iff contains characters not allowed in the hexadecimal system
     */

    public static ByteString ofHexadecimalString(String hexString) {
        Preconditions.checkArgument(hexString.length() % HEX_STRING_CONDITION_SIZE == 0);
        byte[] bytes = HEX_FORMAT.parseHex(hexString);
        return new ByteString(bytes);
    }

    /**
     * The method that returns the number of bytes
     *
     * @return size (int)
     */
    public int size() {
        return bytes.length;
    }

    /**
     * The method that returns the byte interpreted as unsigned at the index
     *
     * @param index (int)
     * @return bytes[] (byte[])
     * @throws IndexOutOfBoundsException iff index is strictly bigger than the bytes length
     */
    public int byteAt(int index) {
        return bytes[index] & MASK_ONE_BYTE;
    }

    /**
     * The method which returns the bytes between the indexes fromIndex (included)
     * and toIndex (excluded) as a long value,the index byte toIndex
     *
     * @param fromIndex (int)
     * @param toIndex   (int)
     * @return result (long)
     * @throws IndexOutOfBoundsException iff the range described by fromIndex and toIndex
     *                                   is not totally included between 0 and the size of the string,
     * @throws IllegalArgumentException  iff the difference between toIndex and fromIndex
     *                                   is superior (included) to the size of long
     */
    public long bytesInRange(int fromIndex, int toIndex) {
        Objects.checkFromToIndex(fromIndex, toIndex, bytes.length);
        Preconditions.checkArgument(toIndex - fromIndex < Long.BYTES);
        long result = 0;
        for (int i = fromIndex; i < toIndex; i++)

            result = result | (long) (byteAt(i)) << (Byte.SIZE * (toIndex - 1 - i));

        return result;
    }

    /**
     * The method that redefines equals for the ByteString
     *
     * @param obj (Object)
     * @return (boolean)
     */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ByteString that)
            return Arrays.equals(bytes, that.bytes);
        else return false;
    }

    /**
     * The method that redefines hashCode for the ByteString
     *
     * @return (int)
     */
    @Override
    public int hashCode() {
        return Arrays.hashCode(bytes);
    }

    /**
     * The method that redefines toString for the ByteString
     *
     * @return (String)
     */
    @Override
    public String toString() {
        return HEX_FORMAT.formatHex(bytes);
    }
}
