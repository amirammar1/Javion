package ch.epfl.javions.adsb;

import ch.epfl.javions.Bits;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;
import ch.epfl.javions.aircraft.IcaoAddress;
import java.util.Objects;

/**
 * This class represents a velocity message
 *
 * @author Paul Tercier (347407)
 * @author Amir Ammar (361110)
 * @Since Step 6
 */
public record AirborneVelocityMessage(long timeStampNs, IcaoAddress icaoAddress, double speed,
                                      double trackOrHeading) implements Message {
    //Initialisation of constants
    //Constant used to extract the first bit
    private static final byte MASK_FIRST_BIT = 0b1;

    private static final int START_ST = 48;
    private static final int DEPEND_SUBTYPE_START = 21;
    private static final int START_DEW_SH = 21;
    private static final int START_VEW_HDG = 11;
    private static final int START_DNS = 10;
    private static final int START_VNS_AS = 0;

    private static final int ST_LENGTH = 3;
    private static final int DEPEND_SUBTYPE_LENGTH = 22;
    private static final int VEW_VNS_HDG_AS_LENGTH = 10;

    private static final int MIN_SUBTYPE_VALUE = 1;
    private static final int MAX_SUBTYPE_VALUE = 4;
    private static final int SUBSONIC_SUBTYPE_VALUE = 1;
    private static final int SUPERSONIC_SUBTYPE_VALUE = 2;


    private static final double HDG_RATIO = Math.pow(2, 10);
    private static final int HDG_MASK = 0xffffff;
    private static final int SPEED_OFFSET = 1;
    private static final int SUBTYPE_CONDITION = 3;

    private static final int SUPERSONIC_FACTOR_IN_KNOT = 4;
    private static final double SUPERSONIC_VELOCITY_VECTOR = Units.convertFrom(SUPERSONIC_FACTOR_IN_KNOT, Units.Speed.KNOT);

    /**
     * The compact constructor for AirborneVelocityMessage
     *
     * @param timeStampNs    (long)
     * @param icaoAddress    (IcaoAddress)
     * @param speed          (double)
     * @param trackOrHeading (double)
     * @throws NullPointerException     iff icaoAddress is null
     * @throws IllegalArgumentException iff timeStampNs, speed trackOrHeading is/are below 0
     */
    public AirborneVelocityMessage {
        Objects.requireNonNull(icaoAddress);

        Preconditions.checkArgument(timeStampNs >= 0 && speed >= 0 && trackOrHeading >= 0);
    }

    /**
     * This method parses the velocity message
     *
     * @param rawMessage (RawMessage)
     * @return AirborneVelocityMessage or null if the message is invalid
     */
    public static AirborneVelocityMessage of(RawMessage rawMessage) {
        long payload = rawMessage.payload();
        long subType = Bits.extractUInt(payload, START_ST, ST_LENGTH);

        if (subType < MIN_SUBTYPE_VALUE || subType > MAX_SUBTYPE_VALUE)
            return null;

        double[] result;
        //Determine the type of the computation
        long dependSubtype = Bits.extractUInt(payload, DEPEND_SUBTYPE_START, DEPEND_SUBTYPE_LENGTH);
        result = (subType == SUBSONIC_SUBTYPE_VALUE || subType == SUPERSONIC_SUBTYPE_VALUE) ?
                groundSpeed(dependSubtype, subType) :
                airSpeed(dependSubtype, subType);

        if (result == null)
            return null;
        else {
            return new AirborneVelocityMessage(
                    rawMessage.timeStampNs(),
                    rawMessage.icaoAddress(),
                    result[0],
                    result[1]);
        }
    }

    /**
     * This private method computes the track and the heading in the ground speed case
     *
     * @param velocityMessage (long)
     * @param subType         (int)
     * @return array with the speed in m/s and the heading in rad (double[])
     */
    private static double[] groundSpeed(long velocityMessage, long subType) {

        byte dew = (byte) ((velocityMessage >>> START_DEW_SH) & MASK_FIRST_BIT);
        int vew = Bits.extractUInt(velocityMessage, START_VEW_HDG, VEW_VNS_HDG_AS_LENGTH);
        byte dns = (byte) ((velocityMessage >>> START_DNS) & MASK_FIRST_BIT);
        int vns = Bits.extractUInt(velocityMessage, START_VNS_AS, VEW_VNS_HDG_AS_LENGTH);

        if (vew == 0 || vns == 0)
            return null;

        double coordinateEastWest = dew == 0 ? -vew + SPEED_OFFSET : vew - SPEED_OFFSET;
        double coordinateNorthSouth = dns == 0 ? -vns + SPEED_OFFSET : vns - SPEED_OFFSET;

        double speed = subType == 1 ?
                Units.convertFrom(Math.hypot(coordinateEastWest, coordinateNorthSouth), Units.Speed.KNOT) :
                SUPERSONIC_VELOCITY_VECTOR * Math.hypot(coordinateEastWest, coordinateNorthSouth);
        double heading = Math.atan2(coordinateEastWest, coordinateNorthSouth) + Math.PI;

        return new double[]{speed, heading};
    }

    /**
     * This private method computes the track and the heading in the air speed case
     *
     * @param velocityMessage (long)
     * @param subType         (long)
     * @return Map with the speed in m/s and the heading in rad (double[]) or return null iff sh is equals to 0
     */
    private static double[] airSpeed(long velocityMessage, long subType) {
        byte sh = (byte) (velocityMessage >>> START_DEW_SH & MASK_FIRST_BIT);
        long hdg = Bits.extractUInt(velocityMessage, START_VEW_HDG, VEW_VNS_HDG_AS_LENGTH) & HDG_MASK;
        long as = Bits.extractUInt(velocityMessage, START_VNS_AS, VEW_VNS_HDG_AS_LENGTH);
        double heading;

        if (sh == 0 || as == 0)
            return null;
        else
            heading = Units.convertFrom(hdg / HDG_RATIO, Units.Angle.TURN);
        double speed = subType == SUBTYPE_CONDITION ?
                Units.convertFrom(as, Units.Speed.KNOT) - Units.convertFrom(SPEED_OFFSET, Units.Speed.KNOT) :
                SUPERSONIC_FACTOR_IN_KNOT * Units.convertFrom(as - SPEED_OFFSET, Units.Speed.KNOT);
        return new double[]{speed, heading};
    }
}
