package ch.epfl.javions;

/**
 * This class defines a record for geographical positions,
 * with methods to convert coordinates between degrees, radians, and T32 units.
 *
 * @author Paul Tercier (347407)
 * @Since Step 1
 */
public record GeoPos(int longitudeT32, int latitudeT32) {


    public static final double VALIDITY_ANGLE_T32 = Units.convert(90, Units.Angle.DEGREE, Units.Angle.T32);

    /**
     * The compact constructor for the GeoPos class
     *
     * @param longitudeT32 (int)
     * @param latitudeT32  (int)
     * @throws IllegalArgumentException iff latitude is invalid
     */
    public GeoPos {
        Preconditions.checkArgument(isValidLatitudeT32(latitudeT32));
    }

    /**
     * The method that returns true when latitudeT32 is between 2e-30 and 2e30
     *
     * @param latitudeT32 (int)
     * @return validity (boolean)
     */
    public static boolean isValidLatitudeT32(int latitudeT32) {
        return -VALIDITY_ANGLE_T32 <= latitudeT32 && latitudeT32 <= VALIDITY_ANGLE_T32;
    }

    /**
     * The method that returns the longitude in rad using units converter
     *
     * @return longitude in rad (int)
     */
    public double longitude() {
        return Units.convertFrom(longitudeT32, Units.Angle.T32);
    }

    /**
     * The method that returns the latitude in rad using units converter
     *
     * @return latitude in rad (int)
     */
    public double latitude() {
        return Units.convertFrom(latitudeT32, Units.Angle.T32);
    }

    /**
     * The method that redefines the to string class for GeoPos
     *
     * @return coordinates (String)
     */
    @Override
    public String toString() {
        return "(" + Units.convert(longitudeT32, Units.Angle.T32, Units.Angle.DEGREE) + "°, "
                + Units.convert(latitudeT32, Units.Angle.T32, Units.Angle.DEGREE) + "°)";
    }
}
