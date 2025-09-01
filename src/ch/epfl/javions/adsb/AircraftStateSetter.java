package ch.epfl.javions.adsb;

import ch.epfl.javions.GeoPos;

/**
 * This interface is intended to be implemented by all classes representing a modifiable state of the aricraft
 *
 * @author Paul Tercier (347407)
 * @Since Step 4
 */
public interface AircraftStateSetter {
    /**
     * Method that changes the time stamps of the last message received from the aircraft with the given value
     *
     * @param timeStampNs (long)
     */
    abstract void setLastMessageTimeStampNs(long timeStampNs);

    /**
     * Method that changes the category of the aircraft at the given value
     *
     * @param category (int)
     */
    abstract void setCategory(int category);

    /**
     * Method that changes the callSign of the aircraft at the given value
     *
     * @param callSign (CallSign)
     */
    abstract void setCallSign(CallSign callSign);

    /**
     * Method that changes the position of the aircraft at the given value
     *
     * @param position (GeoPos)
     */
    abstract void setPosition(GeoPos position);

    /**
     * Method that changes the altitude of the aircraft at the given value
     *
     * @param altitude (double)
     */
    abstract void setAltitude(double altitude);

    /**
     * Method that changes the velocity of the aircraft at the given value
     *
     * @param velocity (double)
     */
    abstract void setVelocity(double velocity);

    /**
     * Method that changes the direction of the aircraft at the given value
     *
     * @param trackOrHeading (double)
     */
    abstract void setTrackOrHeading(double trackOrHeading);
}
