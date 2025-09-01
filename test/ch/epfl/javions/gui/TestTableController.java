package ch.epfl.javions.gui;

import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftDatabase;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * This class represents a test for the AircraftTableController
 *
 * @author M.Schinz
 * @Since Step 10
 */

public final class TestTableController extends Application {

    private static final int MINIMAL_BYTES = 128;
    private static final int ZOOM = 17;
    private static final int NUMBER_OF_MESSAGE = 10;
    private static final int LONGITUDE_ROLEX = 17_389_327;
    private static final int LATITUDE_ROLEX = 11_867_430;

    /**
     * This is the main method for this test, the arguments are useless
     *
     * @param args (String[])
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Method overrides from the application in javafx
     *
     * @param primaryStage the primary stage for this application, onto which
     *                     the application scene can be set.
     *                     Applications may create other stages, if needed, but they will not be
     *                     primary stages.
     * @throws IOException          if there is a throw in the readAllMessages method
     * @throws URISyntaxException   if there is a problem  with the method toURI
     * @throws UncheckedIOException in case there is a problem during the file manipulation inside the aircraftDatabase
     */
    @Override
    public void start(Stage primaryStage) throws IOException, URISyntaxException {

        Path tileCache = Path.of("tile-cache");
        TileManager tileManager =
                new TileManager(tileCache, "tile.openstreetmap.org");
        MapParameters mapParameters =
                new MapParameters(ZOOM, LONGITUDE_ROLEX, LATITUDE_ROLEX);
        BaseMapController baseMapController = new BaseMapController(tileManager, mapParameters);

        // Create the database
        URL dbUrl = getClass().getResource("/aircraft.zip");
        assert dbUrl != null;
        String path = Path.of(dbUrl.toURI()).toString();
        var aircraftDatabase = new AircraftDatabase(path);

        AircraftStateManager asm = new AircraftStateManager(aircraftDatabase);
        ObjectProperty<ObservableAircraftState> sap =
                new SimpleObjectProperty<>();
        AircraftTableController ac =
                new AircraftTableController(asm.states(), sap);
        var root = new StackPane(baseMapController.pane(), ac.pane());
        primaryStage.setScene(new Scene(root));
        primaryStage.show();

        var mi = readAllMessages("messages_20230318_0915.bin")
                .iterator();

        // Animation for the aircraft
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                try {
                    for (int i = 0; i < NUMBER_OF_MESSAGE; i += 1) {
                        Message m = MessageParser.parse(mi.next());
                        if (m != null) asm.updateWithMessage(m);
                        asm.purge();
                    }
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }.start();
    }

    /**
     * Method that reads all the message given a fileName
     *
     * @param fileName (String)
     * @return a list with the rawMessages (List<RawMessage>)
     * @throws IOException if there is a problem with the file
     */
    private static List<RawMessage> readAllMessages(String fileName) throws IOException {

        List<RawMessage> listRawMessage = new ArrayList<>();
        try (DataInputStream s = new DataInputStream(
                new BufferedInputStream(
                        new FileInputStream(fileName)))) {
            byte[] bytes = new byte[RawMessage.LENGTH];
            while (true) {
                if (s.available() < MINIMAL_BYTES)
                    break;

                long timeStampNs = s.readLong();
                int bytesRead = s.readNBytes(bytes, 0, bytes.length);
                assert bytesRead == RawMessage.LENGTH;
                Pair<Long, byte[]> pair = new Pair<>(timeStampNs, bytes);


                RawMessage rawMessage = RawMessage.of(pair.getKey(), pair.getValue());
                if (rawMessage == null)
                    break;
                listRawMessage.add(rawMessage);
            }
        } catch (IOException e) {
            throw new IOException(e);
        }
        return listRawMessage;
    }
}