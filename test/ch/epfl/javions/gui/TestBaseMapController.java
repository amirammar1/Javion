package ch.epfl.javions.gui;

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Units;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.nio.file.Path;

/**
 * This class represents the test for the MapController
 *
 * @author M.Schinz
 * @Since Step 8
 */

public final class TestBaseMapController extends Application {

    //Initialisation of constants
    private static final double LONGITUDE_EPFL = 0.11462;
    private static final double LATITUDE_EPFL = 0.811908;
    /**
     * This is the main method for this test, the arguments are useless
     *
     * @param args (String[])
     */
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        Path tileCache = Path.of("tile-cache");
        TileManager tileManager =
                new TileManager(tileCache, "tile.openstreetmap.org");
        MapParameters mapParameters =
                new MapParameters(17, 17_389_327, 11_867_430);
        BaseMapController baseMapController = new BaseMapController(tileManager, mapParameters);


        BorderPane root = new BorderPane(baseMapController.pane());
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
        baseMapController.centerOn(new GeoPos((int) Units.convert(LONGITUDE_EPFL, Units.Angle.RADIAN, Units.Angle.T32),
                (int) Units.convert(LATITUDE_EPFL, Units.Angle.RADIAN, Units.Angle.T32))

        );
    }
}

