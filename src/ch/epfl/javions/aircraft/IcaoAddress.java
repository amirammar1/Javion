package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * Address ICAO (International Civil Aviation Organization)
 *
 * @author Paul Tercier (347407)
 * @Since Step 2
 */
public record IcaoAddress(String string) {
    //Initialisation of constants
    private static final String REGEX_ICAO_ADDRESS = "[0-9A-F]{6}";
    private static final Pattern STRING_PATTERN = Pattern.compile(REGEX_ICAO_ADDRESS);

    /**
     * Compact constructor for IcaoAddress
     *
     * @param string (String) should respect the regex "[0-9A-F]{6}"
     * @throws IllegalArgumentException iff the string is empty
     * @throws IllegalArgumentException iff the string doesn't respect the regex
     */
    public IcaoAddress {
        Preconditions.checkArgument(STRING_PATTERN.matcher(string).matches());
    }
}
