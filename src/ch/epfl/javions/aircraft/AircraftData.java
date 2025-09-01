package ch.epfl.javions.aircraft;

import java.util.Objects;

/**
 * AircraftData collects the fixed data for the aircraft
 *
 * @author Amir Ammar (361110)
 * @Since Step 2
 */
public record AircraftData(AircraftRegistration registration, AircraftTypeDesignator typeDesignator, String model,
                           AircraftDescription description, WakeTurbulenceCategory wakeTurbulenceCategory) {
    /**
     * Compact constructor for AircraftDescription
     *
     * @param registration           (AircraftRegistration)
     * @param typeDesignator         (AircraftTypeDesignator)
     * @param model                  (String)
     * @param description            (AircraftDescription)
     * @param wakeTurbulenceCategory (WakeTurbulenceCategory)
     * @throws NullPointerException iff registration, typeDesignator, model, description or wakeTurbulenceCategory is/are null
     */
    public AircraftData {
        Objects.requireNonNull(registration);
        Objects.requireNonNull(typeDesignator);
        Objects.requireNonNull(model);
        Objects.requireNonNull(description);
        Objects.requireNonNull(wakeTurbulenceCategory);
    }
}
