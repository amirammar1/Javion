package ch.epfl.javions.gui;


import ch.epfl.javions.Units;
import ch.epfl.javions.adsb.CallSign;
import ch.epfl.javions.aircraft.AircraftData;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * This class represents manage the aircraft table
 *
 * @author Paul Tercier (347407)
 * @author Amir Ammar (361110)
 * @Since Step 10
 */
public final class AircraftTableController {

    //Initialisation of constants
    private static final int WIDTH_ICAO = 60;
    private static final int WIDTH_CALLSIGN_DESCRIPTION = 70;
    private static final int WIDTH_REGISTRATION = 90;
    private static final int WIDTH_MODEL = 230;
    private static final int WIDTH_NUMERICAL = 85;
    private static final int WIDTH_TYPE = 50;
    private static final int DIGITS_LONGITUDE_LATITUDE = 4;
    private static final int DIGITS_ALTITUDE_SPEED = 0;
    private static final int NUMBER_OF_CLICK = 2;
    private static final String LONGITUDE_TEXT_TABLE = "Longitude(°)";
    private static final String LATITUDE_TEXT_TABLE = "Latitude(°)";
    private static final String ALTITUDE_TEXT_TABLE = "Altitude(m)";
    private static final String VELOCITY_TEXT_TABLE = "Vitesse(km/h)";

    //Initiate the attributs
    private static final TableView<ObservableAircraftState> tableView = new TableView<>();
    private final ObjectProperty<ObservableAircraftState> selectedAircraft;

    /**
     * The constructor of the AircraftTableController class
     *
     * @param setObservableAircraftState (ObservableSet<ObservableAircraftState>)
     * @param selectedAircraft           (ObjectProperty<ObservableAircraftState>)
     */
    public AircraftTableController(ObservableSet<ObservableAircraftState> setObservableAircraftState,
                                   ObjectProperty<ObservableAircraftState> selectedAircraft) {

        this.selectedAircraft = selectedAircraft;
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_SUBSEQUENT_COLUMNS);
        tableView.getStylesheets().add("table.css");
        tableView.setTableMenuButtonVisible(true);
        //Events handler

        //Setup all the columns
        //Use function to have better demodulation and avoid repetition
        //ICAOColumn
        Function<ObservableAircraftState, ObservableValue<String>> icaoFunction
                = o -> new ReadOnlyObjectWrapper<>(o).map(c -> c.getIcaoAddress().string());
        tableColumnFix("OACI", icaoFunction, WIDTH_ICAO);
        //CallSignColumn
        Function<ObservableAircraftState, ObservableValue<String>> callSignFunction
                = o -> o.callSignProperty().map(CallSign::string);
        tableColumnFix("Indicatif", callSignFunction, WIDTH_CALLSIGN_DESCRIPTION);
        //RegistrationColumn
        Function<ObservableAircraftState, ObservableValue<String>> registrationFunction
                = o -> new ReadOnlyObjectWrapper<>(o.getAircraftData()).map(c -> c.registration().string());
        tableColumnFix("Immatriculation", registrationFunction, WIDTH_REGISTRATION);
        //ModelColumn
        Function<ObservableAircraftState, ObservableValue<String>> modelFunction
                = o -> new ReadOnlyObjectWrapper<>(o.getAircraftData()).map(AircraftData::model);
        tableColumnFix("Modèle", modelFunction, WIDTH_MODEL);
        //TypeColumn
        Function<ObservableAircraftState, ObservableValue<String>> typeFunction
                = o -> new ReadOnlyObjectWrapper<>(o.getAircraftData()).map(c -> c.typeDesignator().string());
        tableColumnFix("Type", typeFunction, WIDTH_TYPE);
        //DescriptionColumn
        Function<ObservableAircraftState, ObservableValue<String>> descriptionFunction
                = o -> new ReadOnlyObjectWrapper<>(o.getAircraftData()).map(c -> c.description().string());
        tableColumnFix("Description", descriptionFunction, WIDTH_CALLSIGN_DESCRIPTION);

        //Longitude
        Function<ObservableAircraftState, ObservableValue<Double>> longitudeFunction
                = aircraftState -> aircraftState.positionProperty().map(geoPos ->
                Units.convert(geoPos.longitude(),
                        Units.Angle.RADIAN, Units.Angle.DEGREE));
        Function<ObservableAircraftState, ObservableValue<Double>> latitudeFunction
                = aircraftState -> aircraftState.positionProperty().map(geoPos -> Units.convert(geoPos.latitude(),
                Units.Angle.RADIAN, Units.Angle.DEGREE));
        Function<ObservableAircraftState, ObservableValue<Double>> altitudeFunction
                = aircraftState -> aircraftState.altitudeProperty().map(Number::doubleValue);
        Function<ObservableAircraftState, ObservableValue<Double>> velocityFunction
                = aircraftState -> aircraftState.velocityProperty().map(velocityProp -> velocityProp.doubleValue() / Units.Speed.KILOMETER_PER_HOUR);

        tableColumnNumeric(LONGITUDE_TEXT_TABLE, DIGITS_LONGITUDE_LATITUDE, longitudeFunction);
        tableColumnNumeric(LATITUDE_TEXT_TABLE, DIGITS_LONGITUDE_LATITUDE, latitudeFunction);
        tableColumnNumeric(ALTITUDE_TEXT_TABLE, DIGITS_ALTITUDE_SPEED, altitudeFunction);
        tableColumnNumeric(VELOCITY_TEXT_TABLE, DIGITS_ALTITUDE_SPEED, velocityFunction);

        //Add listener
        setObservableAircraftState.addListener((SetChangeListener<ObservableAircraftState>)
                item -> {
                    if (item.wasAdded()) {
                        tableView.getItems().add(item.getElementAdded());
                        tableView.sort();
                    }
                    if (item.wasRemoved()) {
                        tableView.getItems().remove(item.getElementRemoved());
                        tableView.sort();
                    }
                });

        //Add the items
        selectedAircraft.addListener((obs, oldValue, newValue) -> {
            if (tableView.getSelectionModel().getSelectedItem() != null)
                if (!tableView.getSelectionModel().getSelectedItem().equals(newValue)) {
                    tableView.getSelectionModel().select(newValue);
                    tableView.scrollTo(newValue);
                }
        });

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> selectedAircraft.set(newValue));

    }

    /**
     * Method that returns the pane of the AircraftTableController class
     *
     * @return tableView (TableView)
     */
    public TableView<ObservableAircraftState> pane() {
        return tableView;
    }

    /**
     * Method that handles double-click events on a TableView by invoking the provided obsAircraftConsumer
     * callback with the selected aircraft state.
     *
     * @param obsAircraftConsumer (Consumer<ObservableAircraftState>)
     */
    public void setOnDoubleClick(Consumer<ObservableAircraftState> obsAircraftConsumer) {
        tableView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == NUMBER_OF_CLICK)
                obsAircraftConsumer.accept(selectedAircraft.get());
        });
    }

    /**
     * Method that configures and adds a TableColumn to a TableView based on the provided parameters for fixed values
     *
     * @param text     (String)
     * @param function ( Function<ObservableAircraftState, ObservableValue<String>>)
     * @param width    (int)
     */
    private void tableColumnFix(String text,
                                Function<ObservableAircraftState, ObservableValue<String>> function,
                                int width) {
        TableColumn<ObservableAircraftState, String> icaoColumn = new TableColumn<>(text);
        icaoColumn.setCellValueFactory(f ->
                function.apply(f.getValue()));
        icaoColumn.setPrefWidth(width);
        tableView.getColumns().add(icaoColumn);
    }

    /**
     * Method that configures and adds a TableColumn to a TableView based on the provided parameters for numeric columns
     *
     * @param text               (String)
     * @param numberDigitsInCase (int)
     * @param function           (Function<ObservableAircraftState, ObservableValue<Double>>)
     * @throws RuntimeException iff the value can't be parsed
     */
    private void tableColumnNumeric(String text,
                                    int numberDigitsInCase,
                                    Function<ObservableAircraftState, ObservableValue<Double>> function) {
        TableColumn<ObservableAircraftState, String> tableColumn = new TableColumn<>(text);
        NumberFormat numberFormat = NumberFormat.getInstance();
        numberFormat.setMaximumFractionDigits(numberDigitsInCase);
        numberFormat.setMinimumFractionDigits(numberDigitsInCase);

        tableColumn.setCellValueFactory(f -> function.apply(f.getValue()).map(numberFormat::format));

        //Compare the values of the different lines
        tableColumn.setComparator((s1, s2) -> {
            try {
                if (s1.isEmpty() || s2.isEmpty()) return s1.compareTo(s2);
                return Double.compare(numberFormat.parse(s1).doubleValue(), numberFormat.parse(s2).doubleValue());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        });
        tableColumn.setPrefWidth(WIDTH_NUMERICAL);
        tableView.getColumns().add(tableColumn);
        tableColumn.getStyleClass().add("numeric");
    }

}
