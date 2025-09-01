package ch.epfl.javions.adsb;

/**
 * This class represent a message parser
 *
 * @author Amir Ammar (361110)
 * @author Paul Tercier (347407)
 * @Since Step 6
 */
public final class MessageParser {
    //Private constructor
    private MessageParser() {
    }

    /**
     * Method that identify the type of the raw message and return a message of this type
     *
     * @param rawMessage (RawMessage)
     * @return Message
     */
    public static Message parse(RawMessage rawMessage) {

        int typeCode = rawMessage.typeCode();
        //Switch that returns different AirborneMessage depending on the typeCode
        return switch (typeCode) {
            case 1, 2, 3, 4 -> AircraftIdentificationMessage.of(rawMessage);
            case 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 20, 21, 22 -> AirbornePositionMessage.of(rawMessage);
            case 19 -> AirborneVelocityMessage.of(rawMessage);
            default -> null;
        };

    }
}
