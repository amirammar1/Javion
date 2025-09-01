package ch.epfl.javions.gui;

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Units;
import ch.epfl.javions.WebMercator;
import ch.epfl.javions.aircraft.AircraftDescription;
import ch.epfl.javions.aircraft.AircraftTypeDesignator;
import ch.epfl.javions.aircraft.WakeTurbulenceCategory;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

import static javafx.scene.paint.CycleMethod.NO_CYCLE;

/**
 * This class manages the aircraft view on the map
 *
 * @author Paul Tercier (347407)
 * @author Amir Ammar (361110)
 * @Since Step 9
 */
public final class AircraftController {

    //Initialisation of constants
    private static final int MAX_ALTITUDE_FOR_AIRCRAFT = 12000;
    private static final int CONDITION_VISIBLE_ZOOM = 10;
    private static final int BOUNDS_FOR_LABEL = 4;
    private static final int TRAJECTORY_OFFSET = 1;
    private static final String CSS_AIRCRAFT_FILE_NAME = "aircraft.css";
    private static final int OFFSET_FIRST_STOP = 0;
    private static final int OFFSET_SECOND_STOP = 1;
    private static final int START_X_Y_AND_END_Y = 0;
    private static final int END_X = 1;
    private static final String AIRCRAFT_STYLE_STRING = "aircraft";
    private static final String LABEL_STYLE_STRING = "label";
    private static final String TRAJECTORY_STYLE_STRING = "trajectory";
    private static final String TEXT_LABEL_FORMAT = "%s \n %.3s km/h %.0f mètres";
    private static final String UNDEFINED_VELOCITY_STRING = "?";

    //Initiate the attributs
    private final Pane pane;
    private final MapParameters mapParameters;
    private final ObjectProperty<ObservableAircraftState> selectedAircraft;


    /**
     * The constructor of the AircraftController class
     *
     * @param mapParameters              (MapParameters)
     * @param setObservableAircraftState (Set<ObservableAircraftState>)
     * @param selectedAircraft           (Property<ObservableAircraftState>)
     */
    public AircraftController(MapParameters mapParameters,
                              ObservableSet<ObservableAircraftState> setObservableAircraftState,
                              ObjectProperty<ObservableAircraftState> selectedAircraft) {

        this.mapParameters = mapParameters;
        this.selectedAircraft = selectedAircraft;

        //Pane initialisation
        this.pane = new Pane();
        pane.setPickOnBounds(false);
        pane.getStylesheets().add(CSS_AIRCRAFT_FILE_NAME);

        //Listener for the change in the setObservableAircraftState given by the constructor
        changeSetObservableAircraftState(setObservableAircraftState);
    }

    /**
     * Method that returns the pane of the AircraftController class
     *
     * @return pane (Pane)
     */
    public Pane pane() {
        return pane;
    }

    /**
     * Method that creates the listener for the set of aircraft state
     *
     * @param obsSet (ObservableSet<ObservableAircraftState>)
     */
    private void changeSetObservableAircraftState(ObservableSet<ObservableAircraftState> obsSet) {
        obsSet.addListener((SetChangeListener<ObservableAircraftState>)
                change -> {
                    if (change.wasAdded()) {
                        //Group organisation in a tree
                        ObservableAircraftState obsAircraftState = change.getElementAdded();
                        Group aircraftAndLabelGroup = new Group(icon(obsAircraftState), label(obsAircraftState));
                        Group aircraftGroup = new Group(aircraftAndLabelGroup, trajectory(obsAircraftState));

                        aircraftAndLabelGroup.layoutXProperty().bind(
                                Bindings.createDoubleBinding(
                                        () -> WebMercator.x(this.mapParameters.getZoom(),
                                                obsAircraftState.getPosition().longitude()),
                                        mapParameters.zoomProperty(),
                                        obsAircraftState.positionProperty()).subtract(
                                        mapParameters.minXProperty()));

                        aircraftAndLabelGroup.layoutYProperty().bind(
                                Bindings.createDoubleBinding(
                                        () -> WebMercator.y(mapParameters.getZoom(),
                                                obsAircraftState.getPosition().latitude()),
                                        mapParameters.zoomProperty(),
                                        obsAircraftState.positionProperty()).subtract(
                                        mapParameters.minYProperty()));

                        //Set id
                        aircraftGroup.setId(obsAircraftState.getIcaoAddress().string());
                        aircraftAndLabelGroup.setOnMouseClicked(event -> selectedAircraft.set(obsAircraftState));
                        pane.getChildren().add(aircraftGroup);
                        //Bind the viewOrderProperty with the negated altitude
                        aircraftGroup.viewOrderProperty().bind(obsAircraftState.altitudeProperty().negate());
                    } else if (change.wasRemoved()) {
                        String addressString = change.getElementRemoved().getIcaoAddress().string();
                        pane.getChildren().removeIf((node) ->
                                addressString.equals(node.getId()));
                    }
                });
    }

    /**
     * Method that returns a SVGPath that is corresponding to the aircraftState
     *
     * @param aircraftState (ObservableAircraftState)
     * @return aircraftIcon (SVGPath)
     */
    private SVGPath icon(ObservableAircraftState aircraftState) {
        //Declaration of the different var
        AircraftTypeDesignator typeDesignator;
        AircraftDescription description;
        int category;
        WakeTurbulenceCategory wakeTurbulenceCategory;
        //In the case that the aircraft is not found in the database
        if (aircraftState.getAircraftData() != null) {
            //Initialisation
            typeDesignator = aircraftState.getAircraftData().typeDesignator();
            description = aircraftState.getAircraftData().description();
            category = aircraftState.getCategory();
            wakeTurbulenceCategory = aircraftState.getAircraftData().wakeTurbulenceCategory();

        } else {
            //Initialisation
            typeDesignator = new AircraftTypeDesignator("");
            description = new AircraftDescription("");
            category = 0;
            wakeTurbulenceCategory = WakeTurbulenceCategory.UNKNOWN;
        }
        ObjectProperty<AircraftIcon> aircraftIconProperty = new SimpleObjectProperty<>();
        aircraftIconProperty.bind(aircraftState.categoryProperty().map(i -> AircraftIcon.iconFor(
                typeDesignator,
                description,
                category,
                wakeTurbulenceCategory)));

        SVGPath aircraftIcon = new SVGPath();
        aircraftIcon.contentProperty().bind(aircraftIconProperty.map(AircraftIcon::svgPath));
        aircraftIcon.getStyleClass().add(AIRCRAFT_STYLE_STRING);

        if (aircraftIconProperty.get().canRotate())
            aircraftIcon.rotateProperty().bind(aircraftState.trackOrHeadingProperty().divide(Units.Angle.DEGREE));
        else aircraftIcon.rotateProperty().set(0);

        aircraftIcon.fillProperty().bind(
                Bindings.createObjectBinding(() ->
                                ColorRamp.PLASMA.at(altitudeColorFunction(aircraftState.getAltitude())),
                        aircraftState.altitudeProperty()
                ));
        return aircraftIcon;
    }

    /**
     * Method that creates the groupe for the label
     *
     * @param aircraftState (ObservableAircraftState)
     * @return label (Group)
     */
    private Group label(ObservableAircraftState aircraftState) {
        Rectangle rectangle = new Rectangle();
        Text text = new Text();
        //Binding for the text inside the label
        text.textProperty().bind(Bindings.format(TEXT_LABEL_FORMAT,
                fistLineLabel(aircraftState),
                Bindings.when(aircraftState.velocityProperty().isEqualTo(Double.NaN, 0))
                        .then(UNDEFINED_VELOCITY_STRING)
                        .otherwise(aircraftState.velocityProperty()
                                .divide(Units.Speed.KILOMETER_PER_HOUR).asString()),
                aircraftState.altitudeProperty()
        ));


        rectangle.widthProperty().bind(text.layoutBoundsProperty().map(bounds
                -> bounds.getWidth() + BOUNDS_FOR_LABEL));
        rectangle.heightProperty().bind(text.layoutBoundsProperty().map(bounds
                -> bounds.getHeight() + BOUNDS_FOR_LABEL));

        Group label = new Group(rectangle, text);
        label.getStyleClass().add(LABEL_STYLE_STRING);
        label.visibleProperty().bind(mapParameters.zoomProperty().greaterThan(CONDITION_VISIBLE_ZOOM)
                .or(selectedAircraft.isEqualTo(aircraftState)));
        return label;
    }

    /**
     * Method that creates the first line for the label message
     *
     * @param aircraftState (ObservableAircraftState)
     * @return first line (String)
     */
    private String fistLineLabel(ObservableAircraftState aircraftState) {
        if (aircraftState.getAircraftData() != null) {
            if (!aircraftState.getAircraftData().registration().string().isEmpty())
                return aircraftState.getAircraftData().registration().string();
            else
                return aircraftState.getAircraftData().model();
        }
        return aircraftState.getIcaoAddress().string();
    }

    /**
     * Method that creates the trajectory group of the selected airplane iff selectedAircraft is not null
     * the trajectory is constructed line by line and color in function of the altitude of the aircraft.
     *
     * @return trajectory or null iff none of the observable aircraft is selected (Group)
     */
    private Group trajectory(ObservableAircraftState observableAircraftState) {
        Group trajectory = new Group();
        trajectory.getStyleClass().add(TRAJECTORY_STYLE_STRING);
        trajectory.viewOrderProperty().set(observableAircraftState.getAltitude());

        //Check if visible
        trajectory.visibleProperty().bind(selectedAircraft.isEqualTo(observableAircraftState));

        //Listener on the visibility
        trajectory.visibleProperty().addListener((obs, oldBoolean, newBoolean) -> {
            if (newBoolean) {
                trajectory.layoutXProperty().bind(mapParameters.minXProperty().negate());
                trajectory.layoutYProperty().bind(mapParameters.minYProperty().negate());

                trajectoryDraw(trajectory);
                //Listener on the zoom
                mapParameters.zoomProperty().addListener(change -> trajectoryDraw(trajectory));
                //Listener on position changes
                observableAircraftState.getTrajectory().addListener(
                        (ListChangeListener<ObservableAircraftState.AirbornePos>) change -> trajectoryDraw(trajectory));
            }
            if (!newBoolean)
                trajectory.getChildren().clear();
        });
        return trajectory;
    }

    /**
     * Method that returns the coordinates on the javaFx canvas
     *
     * @param geoPos (GeoPos)
     * @return point on the canvas (Point2D)
     */
    private Point2D coordinateCalc(GeoPos geoPos) {
        return new Point2D(
                WebMercator.x(mapParameters.getZoom(), geoPos.longitude()),
                WebMercator.y(mapParameters.getZoom(), geoPos.latitude()));
    }

    /**
     * This method returns the result of the mapping function between altitude expressed in meters and the range 0,1
     * that is used for the color in ColorRamp
     *
     * @param altitude (double)
     * @return result between 0 and 1 (double)
     */
    private double altitudeColorFunction(double altitude) {
        return Math.cbrt(altitude / MAX_ALTITUDE_FOR_AIRCRAFT);
    }

    /**
     * Method that draws the trajectory when called, could be called by default at the selection
     * or by the listeners zoom or trajectory
     *
     * @param groupTrajectory (Group)
     */
    private void trajectoryDraw(Group groupTrajectory) {
        groupTrajectory.getChildren().clear();
        //In fact the loop is not optimal but this is the generalised way to do it : source Ed Discussion
        //https://edstem.org/eu/courses/237/discussion/34403
        for (int i = TRAJECTORY_OFFSET; i < selectedAircraft.get().getTrajectory().size(); i++) {
            Point2D firstPoint = coordinateCalc(selectedAircraft.get()
                    .getTrajectory().get(i - TRAJECTORY_OFFSET).geoPos());
            Point2D secondPoint = coordinateCalc(selectedAircraft.get()
                    .getTrajectory().get(i).geoPos());

            Line newLine = new Line(
                    firstPoint.getX(),
                    firstPoint.getY(),
                    secondPoint.getX(),
                    secondPoint.getY());

            //Get the starting altitude and the ending altitude
            double firstAltitude = selectedAircraft.get().getTrajectory()
                    .get(i - TRAJECTORY_OFFSET).altitude();
            double secondAltitude = selectedAircraft.get().getTrajectory()
                    .get(i).altitude();

            //Color manager
            if (firstAltitude - secondAltitude == 0)
                newLine.setStroke(ColorRamp.PLASMA.at(altitudeColorFunction(firstAltitude)));
            else {
                Color firstColor = ColorRamp.PLASMA.at(altitudeColorFunction(firstAltitude));
                Color secondColor = ColorRamp.PLASMA.at(altitudeColorFunction(secondAltitude));

                Stop firstStop = new Stop(OFFSET_FIRST_STOP, firstColor);
                Stop secondStop = new Stop(OFFSET_SECOND_STOP, secondColor);
                //Gradient
                newLine.setStroke(new LinearGradient(
                        START_X_Y_AND_END_Y, START_X_Y_AND_END_Y,
                        END_X, START_X_Y_AND_END_Y,
                        true, NO_CYCLE,
                        firstStop, secondStop)
                );
            }
            groupTrajectory.getChildren().add(newLine);
        }
    }
}
