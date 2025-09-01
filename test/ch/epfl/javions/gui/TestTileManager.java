package ch.epfl.javions.gui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import java.nio.file.Path;

/**
 * This class tests the map in the GUI
 *
 * @author M.Schinz
 * @Since Step 8
 */
public final class TestTileManager extends Application {

    private static final int ZOOM = 17;
    private static final int LONGITUDE_ROLEX = 67927;
    private static final int LATITUDE_ROLEX = 46357;

    /**
     * This is the main method for this test, the arguments are useless
     *
     * @param args (String[])
     */
    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage primaryStage) throws Exception {
        new TileManager(Path.of("tile-cache"),
                "tile.openstreetmap.org")
                .imageForTileAt(new TileManager.TileId(ZOOM, LONGITUDE_ROLEX, LATITUDE_ROLEX));
        Platform.exit();
    }
}
