package ch.epfl.javions.demodulation;

import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * A class that represents a fixed-size window on a sequence of power samples produced by a power calculator.
 *
 * @author Paul Tercier (347407)
 * @author Amir Ammar (361110)
 * @Since Step 3
 */
public final class PowerWindow {
    //Initialisation of constant
    private static final int TAB_SIZE = 0x10000;

    //Instantiation of private attributes for the class
    private int[] batchEven;
    private int[] batchOdd;
    private int batchSizeTot = 0;
    //Boolean that is true when the window overlaps between the two tables
    private boolean isOverlapping;

    private int absolutPosition;
    private int RelativePosition;
    private final PowerComputer powerComputer;
    private final int windowSize;

    /**
     * Constructor of the PowerWindow class
     *
     * @param stream     (InputStream)
     * @param windowSize (int)
     * @throws IOException when there is a problem with the file
     */
    public PowerWindow(InputStream stream, int windowSize) throws IOException {
        Preconditions.checkArgument(0 < windowSize && windowSize <= TAB_SIZE);
        this.batchEven = new int[TAB_SIZE];
        this.batchOdd = new int[TAB_SIZE];
        this.powerComputer = new PowerComputer(stream, TAB_SIZE);
        this.windowSize = windowSize;
        batchSizeTot += powerComputer.readBatch(batchEven);
        absolutPosition = 0;
        isOverlapping = false;

    }

    /**
     * The method that returns the size of the window
     *
     * @return (int) size of the window
     */
    public int size() {
        return windowSize;
    }

    /**
     * The method that returns the actual position of the window
     *
     * @return (int) the position in the window array
     */
    public long position() {
        return absolutPosition;
    }

    /**
     * The method that checks if the window is full
     *
     * @return (boolean) false iff the window is not full between the index 0 and the position
     * else the method returns rue
     */
    public boolean isFull() {
        return batchSizeTot >= windowSize + absolutPosition;
    }


    /**
     * The method that returns the element in window at the index i
     *
     * @param i (int) the index
     * @return the element i of the window array (int)
     */

    public int get(int i) {
        Objects.checkIndex(i,windowSize);
        if (RelativePosition + i >= TAB_SIZE)
            return batchOdd[i - TAB_SIZE + RelativePosition];
        else
            return batchEven[RelativePosition + i];
    }

    /**
     * The method that advances the windows of one position and if necessary adds new data in the second table
     *
     * @throws IOException iff readBatch throw an exception during the file reading
     */
    public void advance() throws IOException {
        absolutPosition++;
        RelativePosition++;

        if (RelativePosition >= TAB_SIZE && isOverlapping) {
            isOverlapping = false;
            int[] tmp = batchEven;
            batchEven = batchOdd;
            batchOdd = tmp;

            RelativePosition -= TAB_SIZE;
        }

        if (!isOverlapping && RelativePosition + windowSize >= TAB_SIZE) {
            batchSizeTot += powerComputer.readBatch(batchOdd);
            isOverlapping = true;
        }
    }

    /**
     * The method that moves the position of the window offset number of times
     *
     * @param offset (int) the number of times the window need to move
     * @throws IOException iff readBatch throw an exception during the file reading
     */
    public void advanceBy(int offset) throws IOException {
        Preconditions.checkArgument(offset >= 0);
        for (int i = 0; i < offset; i++)
            advance();
    }
}
