package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * Aircraft type indicator
 *
 * @author Paul Tercier (347407)
 * @Since Step 2
 */
public record AircraftTypeDesignator(String string) {
    //Initialisation of constants
    private static final String REGEX_AIRCRAFT_TYPE_DESIGNATOR = "[A-Z0-9]{2,4}";
    private static final Pattern STRING_PATTERN = Pattern.compile(REGEX_AIRCRAFT_TYPE_DESIGNATOR);

    /**
     * Compact constructor for AircraftTypeDesignator
     *
     * @param string (String) should respect the regex "[A-Z0-9]{2,4}"
     * @throws IllegalArgumentException iff the string doesn't respect the regex
     */
    public AircraftTypeDesignator {
        if (!string.isEmpty())
            Preconditions.checkArgument(STRING_PATTERN.matcher(string).matches());
    }
}

