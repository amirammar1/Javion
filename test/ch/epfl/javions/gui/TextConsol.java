package ch.epfl.javions.gui;

import ch.epfl.javions.Units;
import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.aircraft.IcaoAddress;
import javafx.util.Pair;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.Objects;

/**
 * This class represents a test with the console prompt
 *
 * @author M.Schinz
 * @Since Step 7
 */
public final class TextConsol {

    //Initialisation of constants
    private static final AircraftDatabase aircraftDatabase = new AircraftDatabase("Javions/resources/aircraft.zip");
    private static final AircraftStateManager aircraftStateManager = new AircraftStateManager(aircraftDatabase);

    //Declaration of the private attribute
    private static final int NUMBER_OF_MESSAGE = 10;

    /**
     * This is the main method for this test, the arguments are useless
     *
     * @param args (String[])
     * @throws RuntimeException if any thread has interrupted the current thread
     */
    public static void main(String[] args) {
        //Direction arrows given by the Ed
        char[] directions = new char[]{'↑', '↗', '→', '↘', '↓', '↙', '←', '↖'};

        int count = 0;
        long timeStart = System.nanoTime();
        try (DataInputStream s = new DataInputStream(
                new BufferedInputStream(
                        new FileInputStream("Javions/resources/messages_20230318_0915.bin")))) {
            byte[] bytes = new byte[RawMessage.LENGTH];
            while (true) {
                long timeStampNs = s.readLong();
                int bytesRead = s.readNBytes(bytes, 0, bytes.length);
                assert bytesRead == RawMessage.LENGTH;
                Pair<Long, byte[]> pair = new Pair<>(timeStampNs, bytes);


                Message message = MessageParser.parse(
                        Objects.requireNonNull(RawMessage.of(pair.getKey(), pair.getValue())));
                if (message == null)
                    break;

                IcaoAddress ia = message.icaoAddress();
                if (ia != null) {
                    aircraftStateManager.updateWithMessage(message);
                    aircraftStateManager.purge();
                }
                if (count >= NUMBER_OF_MESSAGE) {
                    LinkedList<ObservableAircraftState> listState = new LinkedList<>(aircraftStateManager.states());
                    listState.sort(new AddressComparator());

                    System.out.printf(" %-8s %-10s %-7s %-35s %-10s %-10s %-8s %-8s %-6s %n",
                            "OACI", "Indicatif", "Immat.", "Modèle", "Longitude", "Latitude", "Alt.", "Vit.", "Dir.");
                    for (ObservableAircraftState observableAircraftState : listState) {
                        if (observableAircraftState.getPosition() != null) {

                            double angle = Units.convert(observableAircraftState.getTrackOrHeading(),
                                    Units.Angle.RADIAN, Units.Angle.DEGREE);
                            int index = (int) Math.round((angle % 360) / 45.0) % 8;
                            if (index < 0) {
                                index += 8;
                            }

                            System.out.printf(" %-8s %-10s %-7s %-35s %-10.2f %-10.2f %-8.0f %-8.0f %s %n",
                                    observableAircraftState.getIcaoAddress().string(),
                                    observableAircraftState.getCallSign() != null ?
                                            observableAircraftState.getCallSign().string() : "",
                                    observableAircraftState.getAircraftData() != null ?
                                            observableAircraftState.getAircraftData().registration().string() : "",
                                    observableAircraftState.getAircraftData() != null ?
                                            observableAircraftState.getAircraftData().model() : "",
                                    observableAircraftState.getPosition() != null ?
                                            Units.convert(observableAircraftState.getPosition().longitude(),
                                                    Units.Angle.RADIAN, Units.Angle.DEGREE) : 0,
                                    observableAircraftState.getPosition() != null ?
                                            Units.convert(observableAircraftState.getPosition().latitude(),
                                                    Units.Angle.RADIAN, Units.Angle.DEGREE) : 0,
                                    observableAircraftState.getAltitude(),
                                    observableAircraftState.getVelocity() / Units.Speed.KILOMETER_PER_HOUR,
                                    directions[index]);
                        }
                    }
                    String CSI = "\u001B[";
                    String CLEAR_SCREEN = CSI + "2J";
                    System.out.print(CLEAR_SCREEN);
                    count = 0;
                }
                count++;
                while (System.nanoTime() - timeStart < pair.getKey()) {
                    Thread.sleep(100);
                }
            }
        } catch (IOException ignored) {
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * This class implements Comparator<ObservavleAircraftState>
     *
     * @author Paul Tercier (347407)
     */

    private static class AddressComparator
            implements Comparator<ObservableAircraftState> {
        @Override
        public int compare(ObservableAircraftState o1,
                           ObservableAircraftState o2) {
            String s1 = o1.getIcaoAddress().string();
            String s2 = o2.getIcaoAddress().string();
            return s1.compareTo(s2);
        }
    }
}
