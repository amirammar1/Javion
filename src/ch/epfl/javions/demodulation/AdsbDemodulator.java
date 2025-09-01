package ch.epfl.javions.demodulation;

import ch.epfl.javions.adsb.RawMessage;

import java.io.IOException;
import java.io.InputStream;

/**
 * This class represents a demodulator of ADSB messages
 *
 * @author Amir Ammar (361110)
 * @author Paul Tercier (347407)
 * @Since Step 4
 */
public final class AdsbDemodulator {
    //Instantiation of private attributes for the class
    private final PowerWindow powerWindow;
    private final byte[] bytes = new byte[RawMessage.LENGTH];

    //Initialisation of constants
    private static final int WINDOW_SIZE = 1200;
    private static final int PEAK_FIRST_INDEX_POSITION = 0;
    private static final int PEAK_SECOND_INDEX_POSITION = 10;
    private static final int PEAK_THIRD_INDEX_POSITION = 35;
    private static final int PEAK_FOURTH_INDEX_POSITION = 45;

    private static final int VALLEY_FIRST_INDEX_POSITION = 5;
    private static final int VALLEY_SECOND_INDEX_POSITION = 15;
    private static final int VALLEY_THIRD_INDEX_POSITION = 20;
    private static final int VALLEY_FOURTH_INDEX_POSITION = 25;
    private static final int VALLEY_FIFTH_INDEX_POSITION = 30;
    private static final int VALLEY_SIXTH_INDEX_POSITION = 40;

    private static final int VALLEY_COMPARE_FACTOR = 2;
    private static final int MULTIPLES_SAMPLES_NUMBER = 5;
    private static final int EXPECTED_DF_ATTRIBUT = 17;
    private static final int NUMBER_OF_BITS_IN_ONE_BYTE = 8;

    private static final int WINDOW_COMPARISON_FACTOR = 10;
    private static final int WINDOW_COMPARISON_FIRST_INDEX = 80;
    private static final int WINDOW_COMPARISON_SECOND_INDEX = 85;

    private static final int TIMESTAMPS_FACTOR = 100;

    /**
     * Compact constructor for AdsbDemodulator
     *
     * @param samplesStream (InputStream)
     * @throws IOException in case of in/output mistakes
     */
    public AdsbDemodulator(InputStream samplesStream) throws IOException {
        powerWindow = new PowerWindow(samplesStream, WINDOW_SIZE);
    }

    /**
     * Search the next message and decode it
     *
     * @return the message (RawMessage) or return null if the window is full
     * @throws IOException iff readBatch throw an exception during the file reading
     */
    public RawMessage nextMessage() throws IOException {
        int peakMinusOne = 0;
        int peak = powerWindow.get(PEAK_FIRST_INDEX_POSITION)
                + powerWindow.get(PEAK_SECOND_INDEX_POSITION)
                + powerWindow.get(PEAK_THIRD_INDEX_POSITION)
                + powerWindow.get(PEAK_FOURTH_INDEX_POSITION);
        int peakPlusOne;
        int valley;
        while (powerWindow.isFull()) {
            //We just increase the peak position by 1 in order to get the peakPlusOne
            peakPlusOne = powerWindow.get(PEAK_FIRST_INDEX_POSITION + 1)
                    + powerWindow.get(PEAK_SECOND_INDEX_POSITION + 1)
                    + powerWindow.get(PEAK_THIRD_INDEX_POSITION + 1)
                    + powerWindow.get(PEAK_FOURTH_INDEX_POSITION + 1);

            valley = powerWindow.get(VALLEY_FIRST_INDEX_POSITION)
                    + powerWindow.get(VALLEY_SECOND_INDEX_POSITION)
                    + powerWindow.get(VALLEY_THIRD_INDEX_POSITION)
                    + powerWindow.get(VALLEY_FOURTH_INDEX_POSITION)
                    + powerWindow.get(VALLEY_FIFTH_INDEX_POSITION)
                    + powerWindow.get(VALLEY_SIXTH_INDEX_POSITION);

            if (peakMinusOne < peak && peak > peakPlusOne && peak >= VALLEY_COMPARE_FACTOR * valley) {
                //Variable that contain the DF attribute and used to check if it has a valid value or not
                byte count = 0;
                for (int i = 0; i < MULTIPLES_SAMPLES_NUMBER; i++) {
                    count = (byte) ((count << 1)
                            + ((powerWindow.get(WINDOW_COMPARISON_FIRST_INDEX + WINDOW_COMPARISON_FACTOR * i)
                            < powerWindow.get(WINDOW_COMPARISON_SECOND_INDEX + WINDOW_COMPARISON_FACTOR * i))
                            ? 0 : 1));
                }
                //This method is more optimized than using the size method of RawMessage
                if (count == EXPECTED_DF_ATTRIBUT) {
                    for (int i = MULTIPLES_SAMPLES_NUMBER; i < (NUMBER_OF_BITS_IN_ONE_BYTE * RawMessage.LENGTH); i++) {
                        count = (byte) ((count << 1)
                                + ((powerWindow.get(WINDOW_COMPARISON_FIRST_INDEX + WINDOW_COMPARISON_FACTOR * i)
                                < powerWindow.get(WINDOW_COMPARISON_SECOND_INDEX + WINDOW_COMPARISON_FACTOR * i))
                                ? 0 : 1));
                        if ((i + 1) % NUMBER_OF_BITS_IN_ONE_BYTE == 0) {
                            bytes[i / NUMBER_OF_BITS_IN_ONE_BYTE] = count;
                            count = 0;
                        }
                    }

                    RawMessage rawMessage = RawMessage.of(powerWindow.position() * TIMESTAMPS_FACTOR, bytes);
                    if (rawMessage != null) {
                        powerWindow.advanceBy(WINDOW_SIZE);
                        return rawMessage;
                    }
                }
            }
            peakMinusOne = peak;
            powerWindow.advance();
            peak = peakPlusOne;
        }
        return null;
    }
}