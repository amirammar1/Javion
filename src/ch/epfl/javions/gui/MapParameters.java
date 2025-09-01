package ch.epfl.javions.gui;

import ch.epfl.javions.Math2;
import ch.epfl.javions.Preconditions;
import javafx.beans.property.*;

/**
 * This class represents the all the parameters of the map composed with tiles
 *
 * @author Amir Ammar(361110)
 * @Since Step 8
 */

public final class MapParameters {
    //Initialisation of constants
    private static final int MIN_ZOOM = 6;
    private static final int MAX_ZOOM = 19;

    //Declaration and initialisation of the private attribute
    private final IntegerProperty zoom = new SimpleIntegerProperty();
    private final DoubleProperty minX = new SimpleDoubleProperty();
    private final DoubleProperty minY = new SimpleDoubleProperty();

    /**
     * The constructor of the MapParameters class
     *
     * @param zoom (int)
     * @param minX (int)
     * @param minY (int)
     * @throws IllegalArgumentException iff the zoom is not between (included) 6 and 19
     */
    public MapParameters(int zoom, double minX, double minY) {
        Preconditions.checkArgument(Math2.clamp(MIN_ZOOM, zoom, MAX_ZOOM) == zoom);
        this.zoom.set(zoom);
        this.minX.set(minX);
        this.minY.set(minY);
    }

    /**
     * Method that returns an instance of ReadOnlyIntegerProperty the zoom.
     *
     * @return zoom (ReadOnlyIntegerProperty)
     */
    public ReadOnlyIntegerProperty zoomProperty() {
        return zoom;
    }

    /**
     * Method that returns an instance of ReadOnlyDoubleProperty the minX
     *
     * @return minX (ReadOnlyDoubleProperty)
     */
    public ReadOnlyDoubleProperty minXProperty() {
        return minX;
    }

    /**
     * Method that returns an instance of ReadOnlyDoubleProperty the minY
     *
     * @return minY (ReadOnlyDoubleProperty)
     */
    public ReadOnlyDoubleProperty minYProperty() {
        return minY;
    }

    /**
     * Method that returns the zoom of the map.
     *
     * @return zoom (int)
     */
    public int getZoom() {
        return zoom.get();
    }

    /**
     * Method that returns the minX of the map.
     *
     * @return minX (double)
     */
    public double getMinX() {
        return minX.get();
    }

    /**
     * Method that returns the minY of the map.
     *
     * @return minY (double)
     */
    public double getMinY() {
        return minY.get();
    }

    /**
     * Method that moves the position of the map by a vector (x,y)
     *
     * @param x (double)
     * @param y (double)
     */
    public void scroll(double x, double y) {
        minX.set(minX.get() + x);
        minY.set(minY.get() + y);
    }

    /**
     * Method that changes the zoom by the diffZoom
     *
     * @param diffZoom (int)
     */
    public void changeZoomLevel(int diffZoom) {
        int newZoom = zoom.get() + diffZoom;
        newZoom = Math2.clamp(MIN_ZOOM, newZoom, MAX_ZOOM);
        diffZoom = newZoom - zoom.get();
        zoom.set(newZoom);
        minX.set(Math.scalb(minX.get(), diffZoom));
        minY.set(Math.scalb(minY.get(), diffZoom));
    }
}
