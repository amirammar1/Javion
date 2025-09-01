package ch.epfl.javions;

/**
 * This class computes the CRC
 *
 * @author Amir Ammar(361110)
 * @Since Step 2
 */
public final class Crc24 {
    //Initialisation of constants
    //A constant with a value of 0xFFF409, which is a hexadecimal representation of a number used as a generator
    public final static int GENERATOR = 0xFFF409;
    private static final int SIZE_CRC = 24;
    private static final int MASK_CRC = 0xFFFFFF;
    private static final int MASK_BYTE = 0xFF;

    //Instantiation of the private attribute for the class

    private final int[] crc_table;
    private static final int[] buildTable = new int[256];
    //Constant used to extract the first bit
    private static final byte MASK_FIRST_BIT = 0b1;

    /**
     * Compact constructor for the Crc24 class
     *
     * @param generator (int)
     */
    public Crc24(int generator) {
        crc_table = buildTable(generator);
    }

    /**
     * The method that calculates the CRC
     *
     * @param bytes (table of bytes)
     * @return crc code (int)
     */
    public int crc(byte[] bytes) {
        return crcBytes(bytes);
    }

    /**
     * The method that calculates crc via bit to bit method
     *
     * @param bytes (table of bytes)
     * @return crc code (int)
     */
    private static int crcBitwise(byte[] bytes, int generator) {
        int[] tableBitwise = new int[]{0, generator};
        int crc = 0;
        for (byte aByte : bytes) {
            for (int j = Byte.SIZE - 1; j >= 0; j--)
                crc = ((crc << 1) | (aByte >> j & MASK_FIRST_BIT)) ^ tableBitwise[Bits.testBit(crc, SIZE_CRC - 1) ? 1 : 0];
        }

        for (int i = 0; i < SIZE_CRC; i++)
            crc = (crc << 1) ^ tableBitwise[Bits.testBit(crc, SIZE_CRC - 1) ? 1 : 0];

        return crc & MASK_CRC;
    }

    /**
     * Create the build table that we use to create crc via byte to byte
     *
     * @return build table (table of ints)
     */
    private static int[] buildTable(int generator) {
        for (int i = 0; i < buildTable.length; i++)
            buildTable[i] = crcBitwise(new byte[]{(byte) i},generator);

        return buildTable;
    }

    /**
     * Calculate crc via byte to byte method
     *
     * @param bytes (bytes)
     * @return crc code (int)
     */
    private int crcBytes(byte[] bytes) {

        int crc = 0;
        for (byte aByte : bytes) {
            crc = ((crc << Byte.SIZE) | (aByte & MASK_BYTE))
                    ^ crc_table[Bits.extractUInt(crc, SIZE_CRC - Byte.SIZE, Byte.SIZE)];
        }

        for (int i = 0; i < (SIZE_CRC / Byte.SIZE); i++) {
            crc = (crc << Byte.SIZE)
                    ^ crc_table[Bits.extractUInt(crc, SIZE_CRC - Byte.SIZE, Byte.SIZE)];
        }
        return crc & MASK_CRC;
    }
}