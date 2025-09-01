package ch.epfl.javions.demodulation;

import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;


/**
 * This class takes eight powerNumbers from SamplesDecoder and computes the moving average
 *
 * @author Amir Ammar (361110)
 * @author Paul Tercier (347407)
 * @Since Step 3
 */
public final class PowerComputer {
    //Initialisation of constants
    private static final int BATCH_SIZE_FACTOR = 2;

    private static final int TABLE_POWER_FIRST_POSITION = 0;
    private static final int TABLE_POWER_SECOND_POSITION = 1;
    private static final int TABLE_POWER_THIRD_POSITION = 2;
    private static final int TABLE_POWER_FOURTH_POSITION = 3;
    private static final int TABLE_POWER_FIFTH_POSITION = 4;
    private static final int TABLE_POWER_SIXTH_POSITION = 5;
    private static final int TABLE_POWER_SEVENTH_POSITION = 6;
    private static final int TABLE_POWER_EIGHTH_POSITION = 7;
    private static final int TABLE_POWER_OFFSET = 2;
    private static final int TABLE_POWER_SIZE = 8;

    //Instantiation of private attributes for the class
    private final short[] sh_batch;
    private final SamplesDecoder decoder;
    private final int batchSize;
    private final short[] tablePower = new short[TABLE_POWER_SIZE];


    /**
     * Compact constructor for PowerComputer
     *
     * @param stream    (InputStream)
     * @param batchSize (int) represent the size of the batch ( that contain powers)
     * @author Paul Tercier (347407)
     */
    public PowerComputer(InputStream stream, int batchSize) {
        Preconditions.checkArgument(batchSize % Byte.SIZE == 0 && batchSize > 0);
        decoder = new SamplesDecoder(stream, BATCH_SIZE_FACTOR * batchSize);
        sh_batch = new short[BATCH_SIZE_FACTOR * batchSize];
        this.batchSize = batchSize;
    }

    /**
     * The method that calculates the power of each component and places it into a table
     *
     * @param batch (int[]) the table that will be filled
     * @return (int) number of powers placed in the table
     * @throws IOException              in case of in/output mistakes
     * @throws IllegalArgumentException iff the size of the table don't correspond to the BatchSize
     */
    public int readBatch(int[] batch) throws IOException {
        int powerNumber = decoder.readBatch(sh_batch);
        Preconditions.checkArgument(batch.length == batchSize);

        for (int i = 0; i < BATCH_SIZE_FACTOR * batch.length; i += TABLE_POWER_OFFSET) {

            tablePower[i % TABLE_POWER_SIZE] = sh_batch[i];
            tablePower[(i + 1) % TABLE_POWER_SIZE] = sh_batch[i + 1];

            batch[i / TABLE_POWER_OFFSET] = (int)
                    (Math.pow(tablePower[TABLE_POWER_SECOND_POSITION]
                            - tablePower[TABLE_POWER_FOURTH_POSITION]
                            + tablePower[TABLE_POWER_SIXTH_POSITION]
                            - tablePower[TABLE_POWER_EIGHTH_POSITION], 2)

                            + Math.pow(tablePower[TABLE_POWER_FIRST_POSITION]
                            - tablePower[TABLE_POWER_THIRD_POSITION]
                            + tablePower[TABLE_POWER_FIFTH_POSITION]
                            - tablePower[TABLE_POWER_SEVENTH_POSITION], 2));
        }
        return powerNumber / TABLE_POWER_OFFSET;
    }
}
