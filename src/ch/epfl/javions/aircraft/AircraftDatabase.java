package ch.epfl.javions.aircraft;

import java.io.*;
import java.net.URLDecoder;
import java.util.Objects;
import java.util.zip.ZipFile;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * The class that parses all the .csv files in the Mictronics database
 *
 * @author Paul Tercier (347407)
 * @Since Step 2
 */

public final class AircraftDatabase {
    //Initialisation of constants
    private static final int AIRCRAFT_DATA_FIRST_POSITION = 0;
    private static final int AIRCRAFT_DATA_SECOND_POSITION = 1;
    private static final int AIRCRAFT_DATA_THIRD_POSITION = 2;
    private static final int AIRCRAFT_DATA_FOURTH_POSITION = 3;
    private static final int AIRCRAFT_DATA_FIFTH_POSITION = 4;
    private static final int AIRCRAFT_DATA_SIXTH_POSITION = 5;

    private static final int CSV_START_OFFSET = 3;
    private static final int CSV_END_OFFSET = 1;

    private static final int REGEX_RULES = -1;
    private static final String SEPARATOR = ",";

    //Initiate the attribut
    private final String fileName;

    /**
     * Constructor for AircraftDatabase
     *
     * @param fileName (String) the file name in the /aircraft.zip
     * @throws NullPointerException when the filename is empty
     */
    public AircraftDatabase(String fileName) {
        if (Objects.requireNonNull(fileName).isEmpty()) throw new NullPointerException();
        this.fileName = fileName;
    }

    /**
     * The method that parses in .csv all the five useful information in order to create a AircraftData
     *
     * @param address (IcaoAddress) used in the method in order to find the line with the same address
     * @return (AircraftData) when there is a corresponding IcaoAddress and return a null when there isn't
     * @throws RuntimeException in case there is a problem during the file manipulation
     */
    public AircraftData get(IcaoAddress address) throws IOException {

        String file = fileName;
        file = URLDecoder.decode(file, UTF_8);
        String line;
        int addressLength = address.toString().length();

        try (ZipFile zipFile = new ZipFile(file);

             InputStream inputStream = zipFile.getInputStream(zipFile.getEntry(
                     address.toString().substring(
                             addressLength - CSV_START_OFFSET, addressLength - CSV_END_OFFSET) + ".csv"));

             Reader streamReader = new InputStreamReader(inputStream, UTF_8);
             BufferedReader bufferedReader = new BufferedReader(streamReader)) {

            while ((line = bufferedReader.readLine()) != null) {
                String[] elements = line.split(SEPARATOR, REGEX_RULES);
                if (line.startsWith((address.string())))
                    return new AircraftData(new AircraftRegistration(elements[AIRCRAFT_DATA_SECOND_POSITION]),
                            new AircraftTypeDesignator(elements[AIRCRAFT_DATA_THIRD_POSITION]),
                            elements[AIRCRAFT_DATA_FOURTH_POSITION],
                            new AircraftDescription(elements[AIRCRAFT_DATA_FIFTH_POSITION]),
                            WakeTurbulenceCategory.of(elements[AIRCRAFT_DATA_SIXTH_POSITION]));

                else if (elements[AIRCRAFT_DATA_FIRST_POSITION].compareTo(String.valueOf(address)) > 0) return null;
            }

        }
        return null;
    }
}


