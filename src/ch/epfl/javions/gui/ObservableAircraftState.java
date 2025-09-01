package ch.epfl.javions.gui;

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.adsb.AircraftStateSetter;
import ch.epfl.javions.adsb.CallSign;
import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.IcaoAddress;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


/**
 * This class represents a state of one aircraft
 *
 * @author Paul Tercier (347407)
 * @Since Step 7
 */

public final class ObservableAircraftState implements AircraftStateSetter {
    //Initialisation of constants
    private static final int TIMESTAMP_DEFAULT = 1;
    //Declaration the attributs
    private final IcaoAddress icaoAddress;
    private final AircraftData aircraftData;
    private long timeStampNs;
    private GeoPos lastPosition;

    //Declaration and initialisation of the property
    private final LongProperty lastMessageTimeStampNs = new SimpleLongProperty();
    private final IntegerProperty category = new SimpleIntegerProperty();
    private final ObjectProperty<CallSign> callSign = new SimpleObjectProperty<>();
    private final ObjectProperty<GeoPos> position = new SimpleObjectProperty<>();
    private final DoubleProperty altitude = new SimpleDoubleProperty();
    private final DoubleProperty trackOrHeading = new SimpleDoubleProperty();
    private final DoubleProperty velocity = new SimpleDoubleProperty(Double.NaN);

    //The observable list of trajectory
    private final ObservableList<AirbornePos> trajectory = FXCollections.observableArrayList();
    private final ObservableList<AirbornePos> unmodifiedTrajectory;

    /**
     * The constructor of ObservableAircraftState
     *
     * @param icaoAddress  (IcaoAdress)
     * @param aircraftData (AircraftData)
     * @throws NullPointerException iff the ICAO is null
     */
    public ObservableAircraftState(IcaoAddress icaoAddress, AircraftData aircraftData) {
        if (icaoAddress == null) throw new NullPointerException();
        this.icaoAddress = icaoAddress;
        this.aircraftData = aircraftData;
        this.unmodifiedTrajectory = FXCollections.unmodifiableObservableList(trajectory);
        timeStampNs = TIMESTAMP_DEFAULT;
    }

    /**
     * Method that returns an instance of ReadOnlyLongProperty, the last message timestamp in nanoseconds.
     *
     * @return lastMessageTimeStampNs in nanoseconds (ReadOnlyLongProperty)
     */
    public ReadOnlyLongProperty lastMessageTimeStampNsProperty() {
        return lastMessageTimeStampNs;
    }

    /**
     * Method that returns an instance of ReadOnlyIntegerProperty the category of the aircraft.
     *
     * @return category (ReadOnlyIntegerProperty)
     */
    public ReadOnlyIntegerProperty categoryProperty() {
        return category;
    }

    /**
     * Method that returns an instance of ObjectProperty<CallSign> the callSign of the aircraft.
     *
     * @return callSign (ObjectProperty<CallSign>)
     */
    public ObjectProperty<CallSign> callSignProperty() {
        return callSign;
    }

    /**
     * Method that returns an instance of ObjectProperty<GeoPos> the geoPos of the aircraft.
     *
     * @return position (ObjectProperty<GeoPos>)
     */
    public ObjectProperty<GeoPos> positionProperty() {
        return position;
    }

    /**
     * Method that returns an instance of ReadOnlyDoubleProperty the altitude of the aircraft.
     *
     * @return altitude in meters (ReadOnlyDoubleProperty)
     */
    public ReadOnlyDoubleProperty altitudeProperty() {
        return altitude;
    }

    /**
     * Method that returns an instance of ReadOnlyDoubleProperty the trackOrHeading of the aircraft.
     *
     * @return trackOrHeading in rad (ReadOnlyDoubleProperty)
     */
    public ReadOnlyDoubleProperty trackOrHeadingProperty() {
        return trackOrHeading;
    }

    /**
     * Method that returns an instance of ReadOnlyDoubleProperty the velocity of the aircraft.
     *
     * @return velocity in m/s (ReadOnlyDoubleProperty)
     */
    public ReadOnlyDoubleProperty velocityProperty() {
        return velocity;
    }

    /**
     * Method that returns an instance of ObservableList<AirbornePos> the trackOrHeading of the aircraft.
     *
     * @return unmodifiedTrajectory (ObservableList<AirbornePos>)
     */
    public ObservableList<AirbornePos> trajectoryProperty() {
        return unmodifiedTrajectory;
    }

    /**
     * Method that returns the ICAO address of the aircraft.
     *
     * @return icaoAddress (IcaoAddress)
     */
    public IcaoAddress getIcaoAddress() {
        return icaoAddress;
    }

    /**
     * Method that returns the aircraft date of the aircraft.
     *
     * @return aircraftData (AircraftData)
     */
    public AircraftData getAircraftData() {
        return aircraftData;
    }

    /**
     * Method that returns the last message timestamp of the aircraft.
     *
     * @return lastMessageTimeStampNs in nanoseconds (Long)
     */
    public Long getLastMessageTimeStampNs() {
        return lastMessageTimeStampNs.get();
    }

    /**
     * Method that returns the category of the aircraft.
     *
     * @return category (Integer)
     */
    public Integer getCategory() {
        return category.get();
    }

    /**
     * Method that returns the call sign of the aircraft.
     *
     * @return callSign (CallSign)
     */
    public CallSign getCallSign() {
        return callSign.get();
    }

    /**
     * Method that returns the position of the aircraft.
     *
     * @return position (GeoPos)
     */
    public GeoPos getPosition() {
        return position.get();
    }

    /**
     * Method that returns the altitude of the aircraft.
     *
     * @return altitude in meter (Double)
     */
    public Double getAltitude() {
        return altitude.get();
    }

    /**
     * Method that returns the ICAO address of the aircraft.
     *
     * @return icaoAddress (IcaoAddress)
     */
    public Double getTrackOrHeading() {
        return trackOrHeading.get();
    }

    /**
     * Method that returns the velocity of the aircraft.
     *
     * @return velocity in m/s (Double)
     */
    public Double getVelocity() {
        return velocity.get();
    }

    /**
     * Method that returns the trajectory of the aircraft.
     *
     * @return trajectory (ObservableList<AirbornePos>)
     */
    public ObservableList<AirbornePos> getTrajectory() {
        return trajectory;
    }

    /**
     * Method that sets the new timestamp in nanoseconds
     *
     * @param newTimeStampNs (long)
     */
    @Override
    public void setLastMessageTimeStampNs(long newTimeStampNs) {
        lastMessageTimeStampNs.set(newTimeStampNs);
    }

    /**
     * Method that sets the new category
     *
     * @param newCategory (int)
     */
    @Override
    public void setCategory(int newCategory) {
        category.set(newCategory);
    }

    /**
     * Method that sets the new call sign
     *
     * @param newCallSign (CallSign)
     */
    @Override
    public void setCallSign(CallSign newCallSign) {
        callSign.set(newCallSign);
    }

    /**
     * Method that sets the new position, updates the trajectory when there is a position change
     * if the altitude is known then
     * add the new pair (position, altitude) in the trajectory
     *
     * @param newPosition (GeoPos)
     */
    @Override
    public void setPosition(GeoPos newPosition) {
        position.set(newPosition);
        updateTrajectoryPosition();

    }

    /**
     * Method that sets the new altitude, updates the trajectory when there is an altitude change
     * if the position is known then
     * if trajectory is empty add the pair (position, altitude)
     * if the timestamp is the same replace the last element by the new
     *
     * @param newAltitude (double)
     */
    @Override
    public void setAltitude(double newAltitude) {
        altitude.set(newAltitude);
        updateTrajectoryAltitude();
    }

    /**
     * Method that sets the new trackOrHeading
     *
     * @param newTrackOrHeading (double)
     */
    @Override
    public void setTrackOrHeading(double newTrackOrHeading) {
        trackOrHeading.set(newTrackOrHeading);
    }

    /**
     * Method that sets the new timestamp in nanoseconds
     *
     * @param newVelocity (double)
     */
    @Override
    public void setVelocity(double newVelocity) {
        velocity.set(newVelocity);
    }

    /**
     * This private method updates the trajectory when there is position change
     * if the altitude is known then
     * add the new pair (position, altitude) in the trajectory
     */
    private void updateTrajectoryPosition() {
        if (!position.get().equals(lastPosition) && !Double.isNaN(altitude.get())) {
            trajectory.add(new AirbornePos(position.get(), altitude.get()));
            lastPosition = position.get();
            timeStampNs = lastMessageTimeStampNs.get();
        }
    }

    /**
     * This private method updates the trajectory when there is an altitude change
     * if the position is known then
     * * if trajectory is empty add the pair (position, altitude)
     * * if the timestamp is the same replace the last element by the new
     */
    private void updateTrajectoryAltitude() {
        if (position.get() != null) {
            if (trajectory.isEmpty()) {
                trajectory.add(new AirbornePos(position.get(), altitude.get()));
                lastPosition = position.get();
                timeStampNs = lastMessageTimeStampNs.get();
            }
            if (timeStampNs == lastMessageTimeStampNs.get()) {
                trajectory.set(trajectory.size() - TIMESTAMP_DEFAULT, new AirbornePos(getPosition(), getAltitude()));
                lastPosition = position.get();
            }
        }
    }

    /**
     * This class represents the positions of ObservableAircraftState
     *
     * @author Paul Tercier (347407)
     * @Since Step 7
     */
    public record AirbornePos(GeoPos geoPos, double altitude) {
    }
}
