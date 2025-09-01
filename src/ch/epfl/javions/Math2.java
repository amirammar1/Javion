package ch.epfl.javions;

/**
 * This class provides mathematical functions and operations.
 *
 * @author Paul Tercier (347407)
 * @Since Step 1
 */
public final class Math2 {
    //Private and empty constructor
    private Math2() {
    }

    /**
     * The method that returns a value depending on the value of v, compared to min and max
     *
     * @param min   (int)
     * @param value (int)
     * @param max   (int)
     * @return (int)
     * @throws IllegalArgumentException iff min is strictly below max value
     */
    public static int clamp(int min, int value, int max) {
        Preconditions.checkArgument(min <= max);
        return Math.max(min, Math.min(value, max));
    }

    /**
     * The method that computes arsinh function
     *
     * @return Arcsinh (double)
     */
    public static double asinh(double x) {
        return Math.log(x + Math.hypot(1, x));
    }
}
