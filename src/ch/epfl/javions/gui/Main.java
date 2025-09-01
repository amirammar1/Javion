package ch.epfl.javions.gui;

import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.aircraft.IcaoAddress;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

/**
 * This class is the final version of the project. It includes a radio demodulator if the radio is connected
 * otherwise it takes as first argument the name of the file containing demodulated ADBS messages.
 * An interface with a map and an array will display the planes on the map and update their information over time.
 *
 * @author Paul Tercier (347407)
 * @Since Step 11
 */

public final class Main extends Application {


    //Initialisation of constants
    //Name for the folder that is used for the tiles from openstreetmap
    public static final String TILE_CACHE = "tile-cache";
    //Name of the server where we download the tiles
    public static final String SERVER_OPENSTREETMAP = "tile.openstreetmap.org";
    //The name of the aircraft database
    public static final String AIRCRAFT_ZIP = "/aircraft.zip";

    private static final int DEFAULT_ZOOM = 8;
    private static final int DEFAULT_LONGITUDE = 33530;
    private static final int DEFAULT_LATITUDE = 23070;
    private static final int MIN_WIDTH = 800;
    private static final int MIN_HEIGHT = 600;
    private static final int INDEX_ARGS_FILENAME = 0;
    private static final int PREF_WIDTH = 1000;
    private static final int PREF_HEIGHT = 700;
    private static final int SLEEP_TIME = 10;
    private static final int TIME_FACTOR = 1;
    private static final double ONE_SECOND_IN_NANO = 1e9;

    //Declaration of the private attribute
    private final ConcurrentLinkedQueue<Message> messagesQueue = new ConcurrentLinkedQueue<>();
    private InputStream inputStream;
    private AircraftStateManager aircraftStateManager;
    private final IntegerProperty messageCountProperty = new SimpleIntegerProperty(0);
    private final ObjectProperty<ObservableAircraftState> selectedAircraft = new SimpleObjectProperty<>();
    private long time_last = 0;

    /**
     * The method that calls the launch method from JavaFx
     *
     * @param args (String[])
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * @param primaryStage the primary stage for this application, onto which
     *                     the application scene can be set.
     *                     Applications may create other stages, if needed, but they will not be
     *                     primary stages.
     * @throws FileNotFoundException in case the file doesn't exist
     * @throws URISyntaxException    in case the URL for the aircraft database doesn't exist
     */
    @Override
    public void start(Stage primaryStage) throws FileNotFoundException, URISyntaxException {
        Thread thread;
        if (this.getParameters().getRaw().isEmpty()) {
            //The case where we do have a radio
            inputStream = System.in;
            thread = new Thread(this::messageLive);
        } else {
            //The case where we test without a radio
            inputStream = new FileInputStream(this.getParameters().getRaw().get(INDEX_ARGS_FILENAME));
            thread = new Thread(this::messageHandlerFile);
        }
        thread.setDaemon(true);
        thread.start();
        Path tileCache = Path.of(TILE_CACHE);
        TileManager tileManager =
                new TileManager(tileCache, SERVER_OPENSTREETMAP);

        MapParameters mapParameters =
                new MapParameters(
                        DEFAULT_ZOOM,
                        DEFAULT_LONGITUDE,
                        DEFAULT_LATITUDE);

        BaseMapController baseMapController = new BaseMapController(tileManager, mapParameters);
        //As the instruction §3.3.3
        URL url = getClass().getResource(AIRCRAFT_ZIP);
        assert url != null;
        Path path = Path.of(url.toURI());
        AircraftDatabase aircraftDatabase = new AircraftDatabase(path.toString());

        this.aircraftStateManager = new AircraftStateManager(aircraftDatabase);


        AircraftController aircraftController =
                new AircraftController(
                        mapParameters,
                        aircraftStateManager.states(),
                        selectedAircraft);

        AircraftTableController aircraftTableController =
                new AircraftTableController(aircraftStateManager.states(), selectedAircraft);

        //Add the thread that parses the messages


        //Add the refresh function in the current JavaFx thread
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (System.nanoTime() - time_last >= ONE_SECOND_IN_NANO) {
                    aircraftStateManager.purge();
                    time_last = System.nanoTime();
                }
                for (Message message : messagesQueue) {
                    IcaoAddress ia = message.icaoAddress();
                    try {
                        if (ia != null) {
                            messageCountProperty.set(messageCountProperty.get() + 1);
                            //Add the message in the aircraftStateManager
                            aircraftStateManager.updateWithMessage(message);
                            messagesQueue.remove(message);

                        }
                        //Ignore the exception as it is said in this Ed post
                        //https://edstem.org/eu/courses/237/discussion/38531
                    } catch (IOException ignored) {
                    }
                }
            }
        }.start();

        //Setup all the panes for the GUI
        primaryStage.setTitle("Javions");

        SplitPane splitPane = new SplitPane();
        splitPane.orientationProperty().set(Orientation.VERTICAL);

        StackPane stackPane = new StackPane(baseMapController.pane(), aircraftController.pane());

        BorderPane tablePane = new BorderPane();
        tablePane.setCenter(aircraftTableController.pane());
        StatusLineController statusLineController = new StatusLineController();
        tablePane.setTop(statusLineController.pane());

        splitPane.getItems().addAll(stackPane, tablePane);

        //Pane cosmetics
        splitPane.setPrefWidth(PREF_WIDTH);
        splitPane.setPrefHeight(PREF_HEIGHT);
        splitPane.setMinWidth(MIN_WIDTH);
        splitPane.setMinHeight(MIN_HEIGHT);
        //Set the scene
        primaryStage.setScene(new Scene(splitPane));
        primaryStage.show();

        statusLineController.aircraftCountProperty().bind(Bindings.size(aircraftStateManager.states()));
        statusLineController.messageCountProperty().bind(messageCountProperty);

        Consumer<ObservableAircraftState> aircraftClicked = aircraftState ->
                baseMapController.centerOn(aircraftState.getPosition());
        aircraftTableController.setOnDoubleClick(aircraftClicked);

    }

    /**
     * Method that demodulates all the samples into message
     *
     * @throws RuntimeException if there is a problem with the AdsbDemodulator or with the nextMessage
     */
    private void messageLive() {
        try {
            AdsbDemodulator demodulator = new AdsbDemodulator(inputStream);
            RawMessage actual;
            while (true) {
                actual = demodulator.nextMessage();
                if (actual != null) {
                    Message message = MessageParser.parse(actual);
                    if (message != null) {
                        messagesQueue.add(message);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Method that creates a new thread for messages,
     * and manages all the messages at the right time
     *
     * @throws UncheckedIOException if there is an exception
     */
    private void messageHandlerFile() {
        long timeStart = System.nanoTime();
        try (DataInputStream dataInputStream = new DataInputStream(
                new BufferedInputStream(inputStream))) {
            byte[] bytes = new byte[RawMessage.LENGTH];
            //Loop with a break in case we do not have anymore message
            while (true) {
                long timeStampNs;
                try {
                    timeStampNs = dataInputStream.readLong();
                } catch (EOFException e) {
                    System.out.println("End of the message sample file");
                    break;
                }

                int bytesRead = dataInputStream.readNBytes(bytes, 0, bytes.length);
                assert bytesRead == RawMessage.LENGTH;
                Pair<Long, byte[]> pair = new Pair<>(timeStampNs, bytes);


                Message message = MessageParser.parse(
                        Objects.requireNonNull(RawMessage.of(pair.getKey(), pair.getValue())));

                //The timer for a more realistic simulation when we read a file of messages
                while ((System.nanoTime() - timeStart) * TIME_FACTOR < pair.getKey()) {
                    Thread.sleep(SLEEP_TIME);
                }
                if (message != null)
                    messagesQueue.add(message);
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof IOException) {
                //Wrap an IOException into an UncheckedIOException
                //https://edstem.org/eu/courses/237/discussion/38531
                throw new UncheckedIOException((IOException) e);
            } else {
                throw new RuntimeException(e);
            }
        }
    }
}
