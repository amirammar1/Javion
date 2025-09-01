package ch.epfl.javions;

/**
 * This class contains methods for calculating x and y coordinates
 * on the Web Mercator projection given a zoom level, longitude, and latitude.
 *
 * @author Amir Ammar (361110)
 * @Since Step 1
 */
public class WebMercator {
    //Initialisation of constant
    private static final double HALF_TURN = 0.5;
    private static final int EXPONENT_PROJECTION = 8;

    //Private and empty constructor
    private WebMercator() {
    }

    /**
     * The method that returns the x coordinates for the longitude in rad
     *
     * @param zoomLevel (double)
     * @param longitude (double)
     * @return x coordinate (double)
     */
    public static double x(int zoomLevel, double longitude) {
        return Math.scalb(
                Units.convertTo(longitude,
                        Units.Angle.TURN) + HALF_TURN,
                EXPONENT_PROJECTION + zoomLevel);
    }

    /**
     * The method that returns the y coordinates for the latitude in rad
     *
     * @param zoomLevel (double)
     * @param latitude  (double)
     * @return y coordinate (double)
     */
    public static double y(int zoomLevel, double latitude) {
        return Math.scalb(
                -Units.convertTo(Math2.asinh(Math.tan(latitude)),
                        Units.Angle.TURN) + HALF_TURN,
                EXPONENT_PROJECTION + zoomLevel);
    }
}
