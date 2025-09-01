package ch.epfl.javions.gui;


import ch.epfl.javions.Units;
import ch.epfl.javions.adsb.AircraftStateAccumulator;
import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.aircraft.IcaoAddress;
import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * This class keeps the states of the aircraft updates
 *
 * @author Amir Ammar (361110)
 * @author Paul Tercier (347407)
 * @Since Step 7
 */
public final class AircraftStateManager {

    //Initiate the attributs
    private final Map<IcaoAddress, AircraftStateAccumulator<ObservableAircraftState>> accumulatorMap;
    private final AircraftDatabase aircraftDatabase;
    private final ObservableSet<ObservableAircraftState> observableAircraftStates = FXCollections.observableSet();
    private final ObservableSet<ObservableAircraftState> unmodifiableObservableAircraftStates;
    private long lastMessageTime;

    /**
     * The constructor of AircraftStateManager
     *
     * @param aircraftDatabase (AircraftDatabase)
     */
    public AircraftStateManager(AircraftDatabase aircraftDatabase) {
        this.aircraftDatabase = aircraftDatabase;
        accumulatorMap = new HashMap<>();
        lastMessageTime = 0;
        unmodifiableObservableAircraftStates = FXCollections.unmodifiableObservableSet(observableAircraftStates);
    }

    /**
     * Method that returns the unmodifiable set of ObservableAircraftState
     *
     * @return ObservableList<ObservableAircraftState>
     */
    public ObservableSet<ObservableAircraftState> states() {
        return unmodifiableObservableAircraftStates;
    }

    /**
     * Method that updates AircraftState of the Aircraft that send the message
     *
     * @param message (Message)
     * @throws IOException in case there is a problem during the file manipulation ( AircraftDatabase )
     */
    public void updateWithMessage(Message message) throws IOException {
        lastMessageTime = message.timeStampNs();
        //The case where accumulator map contains the ICAOAddress
        if (accumulatorMap.containsKey(message.icaoAddress())) {
            AircraftStateAccumulator<ObservableAircraftState> aircraftStateAccumulator =
                    accumulatorMap.get(message.icaoAddress());

            aircraftStateAccumulator.update(message);
            if (aircraftStateAccumulator.stateSetter().getPosition() != null)
                observableAircraftStates.add(aircraftStateAccumulator.stateSetter());
        }
        //The case where we have to add new aircraft in the map
        else {
            //Create a new ObservableState
            ObservableAircraftState aircraftStateSetter = new ObservableAircraftState(
                    message.icaoAddress(),
                    aircraftDatabase.get(message.icaoAddress()));


            AircraftStateAccumulator<ObservableAircraftState> aircraftStateAccumulator
                    = new AircraftStateAccumulator<>(aircraftStateSetter);
            aircraftStateAccumulator.update(message);

            if (aircraftStateSetter.getPosition() != null) observableAircraftStates.add(aircraftStateSetter);

            accumulatorMap.put(message.icaoAddress(), aircraftStateAccumulator);
        }
    }

    /**
     * Method that removes, from the set of observableAircraftStates,
     * the AircraftStates which we didn't receive message from the Aircraft in the last minute
     */
    public void purge() {
        observableAircraftStates.removeIf(this::checkPurge);
        accumulatorMap.entrySet().removeIf(accumulatorEntry -> checkPurge(accumulatorEntry.getValue().stateSetter()));
    }

    /**
     * Method that checks if the timestamp of the message is older than a minute
     * if that is the case true else false
     *
     * @param observableAircraftState (ObservableAircraftState)
     * @return isGoodToPurge (boolean)
     */
    private boolean checkPurge(ObservableAircraftState observableAircraftState) {
        return observableAircraftState.getLastMessageTimeStampNs() <
                lastMessageTime - Units.Time.MINUTE * Math.pow(10, 9);
    }
}
