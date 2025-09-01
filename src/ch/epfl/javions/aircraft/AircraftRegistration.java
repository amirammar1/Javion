package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * AircraftRegistration represents the registration number assigned to an aircraft by the relevant aviation authority.
 *
 * @author Paul Tercier (347407)
 * @Since Step 2
 */
public record AircraftRegistration(String string) {
    //Initialisation of constants
    private static final String REGEX_AIRCRAFT_REGISTRATION = "[A-Z0-9 .?/_+-]+";
    private static final Pattern STRING_PATTERN = Pattern.compile(REGEX_AIRCRAFT_REGISTRATION);

    /**
     * Compact constructor for AircraftRegistration
     *
     * @param string (String) should respect the regex "[A-Z0-9 .?/_+-]+"
     * @throws IllegalArgumentException iff the string is empty
     * @throws IllegalArgumentException iff the string doesn't respect the regex
     */
    public AircraftRegistration {
        Preconditions.checkArgument(STRING_PATTERN.matcher(string).matches());
    }
}

