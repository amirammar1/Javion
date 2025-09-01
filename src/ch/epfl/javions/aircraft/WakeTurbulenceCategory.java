package ch.epfl.javions.aircraft;

/**
 * WakeTurbulenceCategory represents all the different wake turbulence category
 *
 * @author Amir Ammar (361110)
 * @Since Step 2
 */
public enum WakeTurbulenceCategory {
    LIGHT, MEDIUM, HEAVY, UNKNOWN;

    /**
     * Method that returns the category of turbulence basis from the String in parameter
     *
     * @param string (String)
     * @return WakeTurbulenceCategory
     */
    public static WakeTurbulenceCategory of(String string) {
        return switch (string) {
            case "L" -> LIGHT;
            case "M" -> MEDIUM;
            case "H" -> HEAVY;
            default -> UNKNOWN;
        };
    }
}
