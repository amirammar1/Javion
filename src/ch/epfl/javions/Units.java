package ch.epfl.javions;

/**
 * This class defines various units of measurement and provides methods for converting between them.
 *
 * @author Amir Ammar (36110)
 * @author Paul Tercier (347407)
 *
 * @Since Step 1
 */
public final class Units {
    //Private and empty constructor
    private Units() {
    }

    //A constant with a value of 0.01 that can be used to convert between centimeters and meters.
    public static final double CENTI = 1e-2;
    //A constant with a value of 1000 that can be used to convert between kilometers and meters.
    public static final double KILO = 1e3;


    /**
     * This class represents the different units for the angle
     *
     * @author Amir Ammar (36110)
     * @author Paul Tercier (347407)
     *
     * @Since Step 1
     */

    public static class Angle {
        //A constant with a value of 1 that represents an angle measurement in radians.
        public static final double RADIAN = 1;
        //A constant with a value of 2 * Pi that represents a full rotation in radians.
        public static final double TURN = (2 * Math.PI);
        //A constant with a value equal to TURN divided by 360, which represents an angle measurement in degrees.
        public static final double DEGREE = TURN / 360;
        //A constant with a value equal to TURN divided by 2 to the power of 32,
        //which is a very small angle measurement that can be used for precise calculations.
        public static final double T32 = TURN / Math.scalb(1, 32);
    }

    /**
     * This class represents the different units for the length
     *
     * @author Amir Ammar (36110)
     * @author Paul Tercier (347407)
     */
    public static class Length {
        //A constant with a value of 1 that represents a unit of length measurement in meters.
        public static final double METER = 1;
        //A constant with a value equal to the CENTI constant multiplied by the METER constant,
        //which represents a unit of length measurement in centimeters.
        public static final double CENTIMETER = CENTI * METER;
        //A constant with a value equal to the KILO constant multiplied by the METER constant,
        //which represents a unit of length measurement in kilometers.
        public static final double KILOMETER = KILO * METER;
        //A constant with a value equal to 2.54 times the CENTI constant,
        //which represents a unit of length measurement in inches.
        public static final double INCH = 2.54 * CENTI;
        //A constant with a value equal to 12 times the INCH constant,
        //which represents a unit of length measurement in feet.
        public static final double FOOT = 12 * INCH;
        //A constant with a value of 1852,
        //which represents a unit of length measurement commonly used in marine navigation.
        public static final double NAUTICAL_MILE = 1852;
    }

    /**
     * This class represents the different units for the time
     *
     * @author Amir Ammar (36110)
     * @author Paul Tercier (347407)
     */
    public static class Time {
        //A constant with a value of 1 that represents a unit of time measurement in seconds.
        public static final double SECOND = 1;
        //A constant with a value of 60, which represents a unit of time measurement in minutes.
        public static final double MINUTE = 60;
        //A constant with a value equal to 60 times the MINUTE constant,
        //which represents a unit of time measurement in hours.
        public static final double HOUR = 60 * MINUTE;
    }

    /**
     * This class represents the different units for the speed
     *
     * @author Amir Ammar (36110)
     * @author Paul Tercier (347407)
     */
    public static class Speed {
        //A constant with a value equal to the NAUTICAL_MILE constant divided by the HOUR constant,
        //which represents a unit of speed measurement in knots (nautical miles per hour).
        public static final double KNOT = Length.NAUTICAL_MILE / Time.HOUR;
        //A constant with a value equal to the KILOMETER constant divided by the HOUR constant,
        //which represents a unit of speed measurement in kilometers per hour.
        public static final double KILOMETER_PER_HOUR = Length.KILOMETER / Time.HOUR;
    }

    /**
     * The method that converts values from one unit type to another
     *
     * @param value    (double)
     * @param fromUnit (double)
     * @param toUnit   (double)
     * @return conversion (double)
     */
    public static double convert(double value, double fromUnit, double toUnit) {
        return value * (fromUnit / toUnit);
    }

    /**
     * The method that converts values from one unit type to the basic unit
     *
     * @param value    (double)
     * @param fromUnit (double)
     * @return conversion (double)
     */
    public static double convertFrom(double value, double fromUnit) {
        return value * fromUnit;
    }

    /**
     * The method that converts values from the basic unit to another unit type
     *
     * @param value  (double)
     * @param toUnit (double)
     * @return conversion (double)
     */
    public static double convertTo(double value, double toUnit) {
        return value / toUnit;
    }

}
