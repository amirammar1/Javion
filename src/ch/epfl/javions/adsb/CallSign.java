package ch.epfl.javions.adsb;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * This class represent the callSign
 *
 * @author Amir Ammar (361110)
 * @author Paul Tercier (347407)
 * @Since Step 2
 */
public record CallSign(String string) {

    private static final Pattern PATTERN = Pattern.compile("[A-Z0-9 ]{0,8}");

    /**
     * Compact constructor
     *
     * @param string (String) should respect the regex "[A-Z0-9]{0,8}"
     * @throws IllegalArgumentException iff the string is empty
     */
    public CallSign {
        Preconditions.checkArgument(string != null);
        Preconditions.checkArgument(PATTERN.matcher(string).matches());
    }
}
