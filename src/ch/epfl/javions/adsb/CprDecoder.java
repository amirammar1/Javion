package ch.epfl.javions.adsb;

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;

/**
 * This class decode the geographic position of the flight with the local position
 *
 * @author Amir Ammar (361110)
 * @Since Step 5
 */
public class CprDecoder {
    private static final double Z_PHI_ZERO = 60;
    private static final double Z_PHI_ONE = 59;

    private static final double DELTA_PHI_ZERO = 1 / Z_PHI_ZERO;
    private static final double DELTA_PHI_ONE = 1 / Z_PHI_ONE;

    private static final double HALF_TURN = 0.5;
    private static final double ANGLE_OFFSET = 1;


    /**
     * Method that returns the geographic position that calculate it via the normelized local positions
     *
     * @param x0         (int) normalized local longitude of the Even message
     * @param y0         (int) normalized local latitude of the Even message
     * @param x1         (int) normalized local longitude of the odd message
     * @param y1         (int) normalized local longitude of the odd message
     * @param mostRecent (int) return the index of the most recent message
     * @return GeoPos the geographic position of the flight
     */

    public static GeoPos decodePosition(double x0, double y0, double x1, double y1, int mostRecent) {
        Preconditions.checkArgument(mostRecent == 0 || mostRecent == 1);

        double zPhi = Math.rint(y0 * Z_PHI_ONE - y1 * Z_PHI_ZERO);

        double latitude0 = DELTA_PHI_ZERO * ((zPhi < 0 ? zPhi + Z_PHI_ZERO : zPhi) + y0);
        double latitude1 = DELTA_PHI_ONE * ((zPhi < 0 ? zPhi + Z_PHI_ONE : zPhi) + y1);

        double latitudeRecent = (mostRecent == 0) ? latitude0 : latitude1;
        double otherLatitude = (mostRecent == 1) ? latitude0 : latitude1;

        final double zLambda0 = zLambdaCompute(latitudeRecent);

        if (zLambda0 != zLambdaCompute(otherLatitude)) {
            return null;
        }

        double longitude;

        if (zLambda0 == 1) longitude = (mostRecent == 0) ? x0 : x1;

        else {
            final double zLambda1 = zLambda0 - 1;
            double zLambda = Math.rint(x0 * zLambda1 - x1 * zLambda0);
            longitude = (mostRecent == 0) ?
                    ((1 / zLambda0) * ((zLambda < 0 ? zLambda + zLambda0 : zLambda) + x0)) :
                    ((1 / zLambda1) * ((zLambda < 0 ? zLambda + zLambda1 : zLambda) + x1));
        }

        // Center value in 0
        if (longitude >= HALF_TURN) longitude -= ANGLE_OFFSET;
        if (latitudeRecent >= HALF_TURN) latitudeRecent -= ANGLE_OFFSET;

        //Converts units
        int latitude32 = (int) Math.rint(Units.convert(latitudeRecent, Units.Angle.TURN, Units.Angle.T32));
        int longitude32 = (int) Math.rint(Units.convert(longitude, Units.Angle.TURN, Units.Angle.T32));

        if (GeoPos.isValidLatitudeT32(latitude32)) return new GeoPos(longitude32, latitude32);

        return null;
    }

    /**
     * Method that calculates the number of zones
     *
     * @param latitude (double)
     * @return (double)
     */
    private static double zLambdaCompute(double latitude) {
        double A = Math.acos(1 - (1 - Math.cos(2 * Math.PI * (1 / Z_PHI_ZERO))) /
                (Math.pow(Math.cos(Units.convertFrom(latitude, Units.Angle.TURN)), 2)));
        return (Double.isNaN(A) ? 1 : Math.floor(2 * Math.PI / A));
    }
}
