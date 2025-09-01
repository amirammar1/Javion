package ch.epfl.javions.gui;

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.WebMercator;
import javafx.application.Platform;
import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;

import java.io.IOException;


/**
 * This class manages the display of the map
 *
 * @author Paul Tercier (347407)
 * @author Amir Ammar (361110)
 * @Since Step 8
 */
public final class BaseMapController {
    //Initialisation of constants
    private static final int WINDOW_WIDTH_HEIGHT = 600;

    //Correspond to the size of one tile (one tile will always be a square)
    private static final int TILE_SIZE = 256;
    private static final int TIME_DELAY = 200;

    //Initiate the attributs
    private final MapParameters mapParameters;
    private final TileManager tileManager;
    private final Canvas canvas;
    private final Pane pane;
    private boolean redrawNeeded = true;

    private Point2D oldCoordinateMouse;

    /**
     * The public constructor of BaseMapController
     *
     * @param tileManager   (TileManager)
     * @param mapParameters (MapParameters)
     */
    public BaseMapController(TileManager tileManager, MapParameters mapParameters) {
        this.mapParameters = mapParameters;
        this.tileManager = tileManager;

        canvas = new Canvas();
        pane = new Pane(canvas);
        pane.setStyle("-fx-background-color: black;");
        pane.setPrefSize(WINDOW_WIDTH_HEIGHT, WINDOW_WIDTH_HEIGHT);


        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());

        //First draw
        redrawOnNextPulse();

        //Call redrawIfNeeded for each pulse
        canvas.sceneProperty().addListener((p, oldS, newS) -> {
            assert oldS == null;
            newS.addPreLayoutPulseListener(this::redrawIfNeeded);
        });

        //Scroll handler
        LongProperty minScrollTime = new SimpleLongProperty();

        pane.setOnScroll(e -> {
            int zoomDelta = (int) Math.signum(e.getDeltaY());
            if (zoomDelta == 0) return;

            long currentTime = System.currentTimeMillis();
            if (currentTime < minScrollTime.get()) return;
            minScrollTime.set(currentTime + TIME_DELAY);
            mapParameters.scroll(e.getX(), e.getY());
            mapParameters.changeZoomLevel(zoomDelta);
            mapParameters.scroll(-e.getX(), -e.getY());
            redrawOnNextPulse();
        });

        //MousePressed handler
        pane.setOnMousePressed(event -> {
            oldCoordinateMouse = new Point2D(event.getX(), event.getY());
            redrawOnNextPulse();
        });

        //MouseDragged handler
        pane.setOnMouseDragged(event -> {
            mapParameters.scroll(oldCoordinateMouse.getX() - event.getX(), oldCoordinateMouse.getY() - event.getY());

            redrawOnNextPulse();
            oldCoordinateMouse = new Point2D(event.getX(), event.getY());

        });

        //Mouse Released handler
        pane.setOnMouseReleased(event -> {
            mapParameters.scroll(oldCoordinateMouse.getX() - event.getX(), oldCoordinateMouse.getY() - event.getY());
            redrawOnNextPulse();
        });

        //Add listeners
        canvas.widthProperty().addListener((observable, oldValue, newValue) -> redrawOnNextPulse());
        canvas.heightProperty().addListener((observable, oldValue, newValue) -> redrawOnNextPulse());

    }


    /**
     * Method that returns the javaFx pane that show the background map
     */
    public Pane pane() {
        return pane;
    }

    /**
     * Method that moves the visible part of the map to be center by the newGeoPosCenter
     *
     * @param newGeoPosCenter (GeoPos)
     */
    public void centerOn(GeoPos newGeoPosCenter) {
        double x = WebMercator.x(mapParameters.getZoom(), newGeoPosCenter.longitude());
        double y = WebMercator.y(mapParameters.getZoom(), newGeoPosCenter.latitude());
        mapParameters.scroll(x - mapParameters.getMinX() - canvas.widthProperty().get() / 2,
                y - mapParameters.getMinY() - canvas.heightProperty().get() / 2);
        pane.heightProperty().get();
        pane.getHeight();
        redrawOnNextPulse();
    }

    /**
     * Method that redraws the map with all the tiles at the right position
     * We do ignore the exceptions thrown if the precondition are not valid
     */
    private void redrawIfNeeded() {
        if (!redrawNeeded) return;
        redrawNeeded = false;

        try {
            int xFirstTile = (int) mapParameters.getMinX() / TILE_SIZE;
            int yFirstTile = (int) mapParameters.getMinY() / TILE_SIZE;
            double xFixedPoint = Math.floor(mapParameters.getMinX() % TILE_SIZE);
            double yFixedPoint = Math.floor(mapParameters.getMinY() % TILE_SIZE);
            for (int i = 0; i < Math.ceil(canvas.widthProperty().get() / TILE_SIZE) + 1; i++) {
                for (int j = 0; j < Math.ceil(canvas.heightProperty().get() / TILE_SIZE) + 1; j++) {
                    canvas.getGraphicsContext2D().drawImage(
                            tileManager.imageForTileAt(
                                    new TileManager.TileId(
                                            mapParameters.getZoom(),
                                            xFirstTile + i,
                                            yFirstTile + j)),
                            i * TILE_SIZE - xFixedPoint,
                            j * TILE_SIZE - yFixedPoint);
                }
            }
            //In case we are in the border of the map we don't want any throws from the precondition isValid
        } catch (IOException | IllegalArgumentException ignored) {
        }
    }

    /**
     * Method that demands a new redraw on the next pulse
     */
    private void redrawOnNextPulse() {
        redrawNeeded = true;
        Platform.requestNextPulse();
    }
}
