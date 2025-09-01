package ch.epfl.javions.adsb;

import ch.epfl.javions.GeoPos;

/**
 * Class that accumulates state of aircraft and updates it
 *
 * @param <T> AircraftStateSetter
 * @author Amir Ammar (361110)
 *
 * @Since Step 6
 */
public final class AircraftStateAccumulator<T extends AircraftStateSetter> {
    private final T stateSetter;
    private AirbornePositionMessage lastEvenMessage;
    private AirbornePositionMessage lastOddMessage;
    private final long MAXIMUM_DIFFERENCE_TIME_BETWEEN_MESSAGE = 10;
    private final int NANO_SECOND_IN_ONE_SECOND = (int) Math.pow(10,9);

    /**
     * The constructor for AircraftStateAccumulator
     *
     * @param stateSetter (AircraftStateAccumulator)
     * @throws NullPointerException iff stateSetter is null
     */
    public AircraftStateAccumulator(T stateSetter) {
        if (stateSetter == null) throw new NullPointerException("stateSetter is null");
        this.stateSetter = stateSetter;
    }

    /**
     * The method that returns the stateSetter
     *
     * @return T extends AircraftStateSetter
     */
    public T stateSetter() {
        return stateSetter;
    }

    /**
     * The method that updates the state of aircraft
     *
     * @param message (Message)
     */
    public void update(Message message) {

        stateSetter.setLastMessageTimeStampNs(message.timeStampNs());
        switch (message) {
            case AircraftIdentificationMessage aim -> {
                stateSetter.setCategory(aim.category());
                stateSetter.setCallSign(aim.callSign());
            }

            case AirbornePositionMessage apm -> {
                stateSetter.setAltitude(apm.altitude());
                if (apm.parity() == 0)
                    lastEvenMessage = apm;
                else
                    lastOddMessage = apm;

                //This value is in second
                if (lastEvenMessage != null && lastOddMessage != null
                        && MAXIMUM_DIFFERENCE_TIME_BETWEEN_MESSAGE * NANO_SECOND_IN_ONE_SECOND >= ((apm.parity() == 0)
                        ? lastEvenMessage.timeStampNs() - lastOddMessage.timeStampNs()
                        : lastOddMessage.timeStampNs() - lastEvenMessage.timeStampNs())) {

                    int timeDiff = (int) (lastEvenMessage.timeStampNs() - lastOddMessage.timeStampNs());

                    if(MAXIMUM_DIFFERENCE_TIME_BETWEEN_MESSAGE * NANO_SECOND_IN_ONE_SECOND >= ((apm.parity() == 0)
                            ? timeDiff : -timeDiff)) {

                        GeoPos pos = CprDecoder.decodePosition(lastEvenMessage.x(),
                                lastEvenMessage.y(),
                                lastOddMessage.x(),
                                lastOddMessage.y(),
                                apm.parity());

                        if (pos != null) stateSetter.setPosition(pos);
                    }
                }
            }

            case AirborneVelocityMessage avm -> {
                stateSetter.setVelocity(avm.speed());
                stateSetter.setTrackOrHeading(avm.trackOrHeading());
            }
            default -> {
            }
        }
    }

}
