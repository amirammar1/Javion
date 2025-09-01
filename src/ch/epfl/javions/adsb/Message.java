package ch.epfl.javions.adsb;

import ch.epfl.javions.aircraft.IcaoAddress;

/**
 * This interface is intended to be implemented by all classes representing parsed ADS-B messages
 *
 * @author Paul Tercier (347407)
 * @Since Step 4
 */
public interface Message {
    /**
     * Method that returns the time stamp of the message in nanoseconds
     *
     * @return (long) time stamp of the message
     */
    abstract public long timeStampNs();

    /**
     * Method that returns the ICAO address of the sender
     *
     * @return (IcaoAddress) icaoAddress of the sender
     */
    abstract public IcaoAddress icaoAddress();

}
