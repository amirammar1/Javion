package ch.epfl.javions;

/**
 * This class provides a method to check whether a given argument meets certain conditions or not.
 *
 * @author Paul Tercier (347407)
 * @author Amir Ammar (361110)
 * @Since Step 1
 */
public final class Preconditions {
    //Private and empty constructor
    private Preconditions() {
    }

    /**
     * The method that throws a IllegalArgumentException iff the shouldBeTrue is false
     *
     * @param shouldBeTrue (boolean)
     * @throws  IllegalArgumentException iff the condition is not respected (false)
     */
    public static void checkArgument(boolean shouldBeTrue) {
        if (!shouldBeTrue) throw new IllegalArgumentException();
    }

}
