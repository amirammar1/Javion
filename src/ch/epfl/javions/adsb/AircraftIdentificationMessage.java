package ch.epfl.javions.adsb;

import ch.epfl.javions.Bits;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.aircraft.IcaoAddress;


/**
 * This class represents an ADB-S identification message.
 *
 * @author Amir Ammar (361110)
 * @author Paul Tercier (347407)
 * @Since Step 5
 */
public record AircraftIdentificationMessage(long timeStampNs, IcaoAddress icaoAddress, int category,
                                            CallSign callSign) implements Message {
    //Initialisation of constants
    private final static byte CHAR_NUMBER_IN_INDICATIVE = 8;
    private final static int NUMBER_BITS_OF_INDICATIVE = 6;
    private final static int START_POSITION_FIRST_INDICATIVE = 42;
    private final static int NUMBER_BITS_OF_CATEGORY_PARTIAL = 3;
    private final static int NUMBER_BITS_OF_14_TYPE_CODE_IN_CATEGORY = 4;
    private final static int VALUE_SUB_TYPE_CODE = 14;
    private final static int START_POSITION_CATEGORY = 48;

    private final static byte CODE_ALPHABET_A = 1;
    private final static byte CODE_ALPHABET_Z = 26;

    private final static byte CODE_NUMBER_0 = 48;
    private final static byte CODE_NUMBER_9 = 57;

    private final static byte CODE_SPACE = 32;
    private final static byte UNICODE_OF_A = 64;

    /**
     * The compact constructor for AircraftIdentificationMessage
     *
     * @param timeStampNs (long)
     * @param icaoAddress (IcaoAddress)
     * @param category    (int)
     * @param callSign    (CallSign)
     * @throws NullPointerException     iff icaoAddress is null or callSign is null
     * @throws IllegalArgumentException iff timeStampNs is below 0
     */
    public AircraftIdentificationMessage {
        if (icaoAddress == null || callSign == null)
            throw new NullPointerException();
        Preconditions.checkArgument(timeStampNs >= 0);
    }

    /**
     * This method returns the identification message corresponding to the given raw message,
     * or null if at least one of the characters of the code it contains is invalid
     *
     * @param rawMessage (RawMessage)
     * @return the identification message or null
     */
    public static AircraftIdentificationMessage of(RawMessage rawMessage) {

        int typeCodeOf = rawMessage.typeCode();
        long payload = rawMessage.payload();
        int ca = Bits.extractUInt(payload, START_POSITION_CATEGORY, NUMBER_BITS_OF_CATEGORY_PARTIAL);
        int categoryOf = ca | (VALUE_SUB_TYPE_CODE - typeCodeOf) << NUMBER_BITS_OF_14_TYPE_CODE_IN_CATEGORY;
        //Parse the callSign
        StringBuilder callSignString = new StringBuilder();
        for (int i = 0; i < CHAR_NUMBER_IN_INDICATIVE; i++) {
            char indicativeCharacter = (char) (Bits.extractUInt(payload,
                    (START_POSITION_FIRST_INDICATIVE - (i * NUMBER_BITS_OF_INDICATIVE)),
                    NUMBER_BITS_OF_INDICATIVE));

            if (CODE_ALPHABET_A <= indicativeCharacter && indicativeCharacter <= CODE_ALPHABET_Z)
                callSignString.append((char) (indicativeCharacter + UNICODE_OF_A));
            else if (CODE_NUMBER_0 <= indicativeCharacter && indicativeCharacter <= CODE_NUMBER_9)
                callSignString.append(indicativeCharacter);
            else if (indicativeCharacter == CODE_SPACE ){
                callSignString.append(indicativeCharacter);}
            else return null;
        }
        CallSign callSignOf = new CallSign(callSignString.toString().stripTrailing());


        return new AircraftIdentificationMessage(rawMessage.timeStampNs(),
                rawMessage.icaoAddress(),
                categoryOf ,
                callSignOf);
    }


}
