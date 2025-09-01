package ch.epfl.javions.adsb;

import ch.epfl.javions.Bits;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;
import ch.epfl.javions.aircraft.IcaoAddress;

/**
 * This class represents an ADSB flight position message of the type
 *
 * @author Amir Ammar (361110)
 * @author Paul Tercier (347407)
 * @Since Step 5
 */
public record AirbornePositionMessage(long timeStampNs, IcaoAddress icaoAddress, double altitude, int parity, double x,
                                      double y) implements Message {
    //Initialisation of constants
    //Constant used to extract the first bit
    private static final byte MASK_FIRST_BIT = 0b1;
    private static final double LAT_CPR = Math.scalb(2, 16);
    private static final int START_PARITY = 34;
    private static final int START_ALT = 36;
    private static final int ALT_SIZE = 12;
    private static final int START_X = 0;
    private static final int START_Y = 17;
    private static final int X_Y_SIZE = 17;
    private static final int POSITION_Q = 4;
    private static final int MULTIPLICATION_ALTITUDE = 25;

    private static final int START_BYTE_A_IN_ALT = 6;
    private static final int START_BYTE_B_IN_ALT = 1;
    private static final int START_BYTE_C_IN_ALT = 7;
    private static final int START_BYTE_D_IN_ALT = 0;

    private static final int C_GROUP_LENGTH = 3;
    private static final int DAB_GROUP_LENGTH = 9;

    private static final int MULTIPLICATION_C_GROUP = 100;
    private static final int MULTIPLICATION_DAB_GROUP = 500;

    private static final int GRAY_OFFSET = 1300;

    private static final int GROUP_FIRST_INVALID_VALUE = 0;
    private static final int GROUP_SECOND_INVALID_VALUE = 5;
    private static final int GROUP_THIRD_INVALID_VALUE = 6;

    private static final int BYTES_GROUP_SIZE = 4;
    private static final int BYTES_GROUP_FIRST_POSITION = 0;
    private static final int BYTES_GROUP_SECOND_POSITION = 1;
    private static final int BYTES_GROUP_THIRD_POSITION = 2;
    private static final int BYTES_GROUP_FOURTH_POSITION = 3;
    private static final int BYTES_GROUP_FACTOR_POSITION = 2;

    private static final int DAB_GROUPE_FIRST_SHIFT = 6;
    private static final int DAB_GROUPE_SECOND_SHIFT = 3;

    private static final int DAB_GROUP_DECODED_CONDITION = 2;
    private static final int DAB_GROUP_DECODED_REPLACE_VALUE = 6;

    private static final int FIRST_GRAY_CASE = 1;

    private static final int ALTITUDE_OFFSET = 1000;

    //LSB stands for least significant bit
    private static final int CONDITION_LSB = 7;
    private static final int REPLACE_LSB = 5;

    /**
     * The compact constructor for AirbornePositionMessage
     *
     * @param timeStampNs (long)
     * @param icaoAddress (IcaoAddress)
     * @param altitude    (double)
     * @param parity      (int)
     * @param x           (double)
     * @param y           (double)
     * @throws NullPointerException     iff icaoAddress is null
     * @throws IllegalArgumentException iff timeStamp is (strictly) below 0
     *                                  or the parity is not between 0 (included) and 1 (excluded)
     */
    public AirbornePositionMessage {
        if (icaoAddress == null) throw new NullPointerException();
        Preconditions.checkArgument(timeStampNs >= 0 &&
                (parity == 0 || parity == 1) && x >= 0 && x < 1 && y >= 0 && y < 1);
    }

    /**
     * The method that returns the flight positioning message corresponding to the given raw message,
     * or null if the altitude is invalid
     *
     * @param rawMessage (RawMessage)
     * @return positioning message (AirbornePositionMessage) or null if altitude invalid
     */
    public static AirbornePositionMessage of(RawMessage rawMessage) {
        long payload = rawMessage.payload();

        //Unit convert
        double x = Bits.extractUInt(payload, START_X, X_Y_SIZE) / LAT_CPR;
        double y = Bits.extractUInt(payload, START_Y, X_Y_SIZE) / LAT_CPR;

        int parity = (int) ((payload >> START_PARITY) & MASK_FIRST_BIT);

        int alt = Bits.extractUInt(payload, START_ALT, ALT_SIZE);

        byte q = (byte) ((alt >> POSITION_Q) & MASK_FIRST_BIT);

        double altitude;

        if (q == FIRST_GRAY_CASE)
            //Extract altitude from ALT without the q in position 4
            altitude = ((Bits.extractUInt(alt, POSITION_Q + 1, ALT_SIZE - POSITION_Q - 1) << POSITION_Q) |
                    (Bits.extractUInt(alt, 0, POSITION_Q)))
                    * MULTIPLICATION_ALTITUDE - ALTITUDE_OFFSET;
        else {
            byte[] bytesInGroup = new byte[BYTES_GROUP_SIZE];
            for (int i = 0; i < BYTES_GROUP_SIZE - 1; i++) {
                // Extraction of the bytes and putting them in one byte
                // Each byte represent a group ( first element represent A / second element represent B...)
                bytesInGroup[BYTES_GROUP_FIRST_POSITION] = (byte) (bytesInGroup[BYTES_GROUP_FIRST_POSITION]
                        | (((alt >> (START_BYTE_A_IN_ALT + BYTES_GROUP_FACTOR_POSITION * i)) & MASK_FIRST_BIT) << i));

                bytesInGroup[BYTES_GROUP_SECOND_POSITION] = (byte) (bytesInGroup[BYTES_GROUP_SECOND_POSITION]
                        | (((alt >> (START_BYTE_B_IN_ALT + BYTES_GROUP_FACTOR_POSITION * i)) & MASK_FIRST_BIT) << i));

                bytesInGroup[BYTES_GROUP_THIRD_POSITION] = (byte) (bytesInGroup[BYTES_GROUP_THIRD_POSITION]
                        | (((alt >> (START_BYTE_C_IN_ALT + BYTES_GROUP_FACTOR_POSITION * i)) & MASK_FIRST_BIT) << i));

                bytesInGroup[BYTES_GROUP_FOURTH_POSITION] = (byte) (bytesInGroup[BYTES_GROUP_FOURTH_POSITION]
                        | (((alt >> (START_BYTE_D_IN_ALT + BYTES_GROUP_FACTOR_POSITION * i)) & MASK_FIRST_BIT) << i));

            }
            byte cGroup = bytesInGroup[BYTES_GROUP_THIRD_POSITION];

            int dabGroup = bytesInGroup[BYTES_GROUP_FOURTH_POSITION] << DAB_GROUPE_FIRST_SHIFT
                    | bytesInGroup[BYTES_GROUP_FIRST_POSITION] << DAB_GROUPE_SECOND_SHIFT
                    | bytesInGroup[BYTES_GROUP_SECOND_POSITION];

            int cGroupDecoded = 0;
            int dabGroupDecoded = 0;

            for (int i = 0; i < C_GROUP_LENGTH; i++)
                //decode gray code of c group
                cGroupDecoded = cGroupDecoded ^ (cGroup >>> i);


            if (cGroupDecoded == GROUP_FIRST_INVALID_VALUE
                    || cGroupDecoded == GROUP_SECOND_INVALID_VALUE
                    || cGroupDecoded == GROUP_THIRD_INVALID_VALUE)
                return null;

            if (cGroupDecoded == CONDITION_LSB)
                cGroupDecoded = REPLACE_LSB;

            for (int i = 0; i < DAB_GROUP_LENGTH; i++)
                //decode gray code of dab group
                dabGroupDecoded = (byte) (dabGroupDecoded ^ (dabGroup >>> i));

            if (dabGroupDecoded % DAB_GROUP_DECODED_CONDITION == 1)
                cGroupDecoded = DAB_GROUP_DECODED_REPLACE_VALUE - cGroupDecoded;

            altitude = cGroupDecoded * MULTIPLICATION_C_GROUP
                    + dabGroupDecoded * MULTIPLICATION_DAB_GROUP - GRAY_OFFSET;
        }
        //Altitude is in foot , it must be converted to meter
        return new AirbornePositionMessage(rawMessage.timeStampNs(), rawMessage.icaoAddress(),
                Units.convertFrom(altitude, Units.Length.FOOT), parity, x, y);
    }
}
