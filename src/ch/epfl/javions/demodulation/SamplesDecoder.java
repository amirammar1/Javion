package ch.epfl.javions.demodulation;

import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * The class that transforms bytes for the AirSpy radio into batch of 12 bits signed.
 *
 * @author Paul Tercier (347407)
 * @Since Step 3
 */
public final class SamplesDecoder {
    //Initialisation of constants
    private static final int BYTE_BATCH_COMPARISON_FACTOR = 2;
    private static final int SAMPLE_OFFSET = 0x800;
    private static final int BYTE_OFFSET = 8;


    //Declaration of private attributes for the class
    private final InputStream stream;
    private final byte[] bytes;

    /**
     * Compact constructor for SamplesDecoder
     *
     * @param stream    (InputStream)
     * @param batchSize (int) represent the size of the batch
     * @throws IllegalArgumentException iff the batchSize is strictly positive
     * @throws NullPointerException     iff the InputStream is null
     */
    public SamplesDecoder(InputStream stream, int batchSize) {
        Preconditions.checkArgument(0 < batchSize);
        Objects.requireNonNull(stream);

        this.stream = stream;
        this.bytes = new byte[batchSize * BYTE_BATCH_COMPARISON_FACTOR];
    }

    /**
     * The method that reads the flot given to the constructor reads n bytes (n corresponding to the batchSize (int)
     * during the initialization and converts them into signed bytes
     *
     * @param batch (short[])
     * @return (int)
     * @throws java.io.IOException      in case of in/output mistakes
     * @throws IllegalArgumentException iff the table size isn't equals to the batchSize
     */
    public int readBatch(short[] batch) throws IOException {
        Preconditions.checkArgument(bytes.length / BYTE_BATCH_COMPARISON_FACTOR == batch.length);
        int countPowerSample = 0;
        int readByte = stream.readNBytes(bytes, 0, bytes.length);

        for (int i = 0; i < batch.length; i++)
            if (readByte >= BYTE_BATCH_COMPARISON_FACTOR) {

                batch[i] = (short) (((
                                Byte.toUnsignedInt(bytes[BYTE_BATCH_COMPARISON_FACTOR * i + 1])
                                << BYTE_OFFSET) |
                        Byte.toUnsignedInt(bytes[BYTE_BATCH_COMPARISON_FACTOR * i]))
                        - SAMPLE_OFFSET);

                countPowerSample++;
                readByte -= BYTE_BATCH_COMPARISON_FACTOR;
            }

        return countPowerSample;
    }
}
