package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * Class that represents the Aircraft description following a precise regex
 *
 * @author Paul Tercier (347407)
 * @Since Step 2
 */
public record AircraftDescription(String string) {
    //Initialisation of constants
    private static final String REGEX_AIRCRAFT_DESCRIPTION = "[ABDGHLPRSTV-][0123468][EJPT-]";
    private static final Pattern STRING_PATTERN = Pattern.compile(REGEX_AIRCRAFT_DESCRIPTION);

    /**
     * Compact constructor for AircraftDescription
     * @param string (String) should respect the regex "[ABDGHLPRSTV-][0123468][EJPT-]"
     * @throws IllegalArgumentException iff the string doesn't respect the regex
     */
    public AircraftDescription {
        if (!string.isEmpty())
            Preconditions.checkArgument(STRING_PATTERN.matcher(string).matches());
    }
}

