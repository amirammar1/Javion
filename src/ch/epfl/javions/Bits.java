package ch.epfl.javions;

import static java.util.Objects.*;

/**
 * This class represents a sequence of bytes and provides methods to manipulate and convert them.
 * @author Paul Tercier (347407)
 * @Since Step 1
 */

public final class Bits {
    //Initialisation of constants
    private static final long ONE_LONG = 1L;

    private static final int VALUE_MIN_SIZE = 0;
    private static final int VALUE_MAX_SIZE = 32;

    //Private and empty constructor
    private Bits() {
    }

    /**
     * The method that extracts from the value a range from the start with a size
     *
     * @param value (long)
     * @param start (int)
     * @param size  (int)
     * @return unsigned (int)
     * @throws IndexOutOfBoundsException iff the size is not strictly greater than 0 and strictly less than 32
     * @throws IllegalArgumentException  iff the range described by start and size
     *                                   is not totally included between 0 (included) and 64 (excluded),
     */
    public static int extractUInt(long value, int start, int size) {
        Preconditions.checkArgument(size > VALUE_MIN_SIZE && size < VALUE_MAX_SIZE);
        checkFromIndexSize(start, size, Long.SIZE);

        long mask = (ONE_LONG << size) - 1;
        mask = mask << start;
        long result = value & mask;
        result = result >>> start;

        return (int) result;
    }

    /**
     * The method that returns true iff the bit value at the index is 1
     *
     * @param value (long)
     * @param index (int)
     * @return (boolean)
     * @throws IllegalArgumentException iff index is not between 0 (included) and 64 (excluded).
     */
    public static boolean testBit(long value, int index) {
        checkIndex(index, Long.SIZE);

        long mask = ONE_LONG << index;
        return (value & mask) != 0;
    }
}
