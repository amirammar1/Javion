package ch.epfl.javions.gui;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;

/**
 * This class represents a manages the line of states
 *
 * @author Paul Tercier (347407)
 * @Since Step 11
 */
public final class StatusLineController {

    //Declaration the attributs
    private final BorderPane pane;
    //Initialisation and declaration of the property
    private final IntegerProperty aircraftCountProperty = new SimpleIntegerProperty();
    private final LongProperty messageCountProperty = new SimpleLongProperty();

    /**
     * The constructor for the StatusLineController Class
     */
    public StatusLineController() {
        pane = new BorderPane();
        pane.getStylesheets().add("status.css");
        //The text at the left position on the line
        Text aircraftCountText = new Text(aircraftCountProperty().toString());
        aircraftCountText.textProperty().bind(aircraftCountProperty.asString("Aéronefs visibles : %d"));
        pane.setLeft(aircraftCountText);
        //The text at the right position on the line
        Text messageCountText = new Text(messageCountProperty().toString());
        messageCountText.textProperty().bind(messageCountProperty.asString("Messages reçus : %d"));
        pane.setRight(messageCountText);
    }

    /**
     * Method that returns the pane of the StatusLineController class
     *
     * @return pane (Pane)
     */
    public Pane pane() {
        return this.pane;
    }

    /**
     * Method that returns an instance of IntegerProperty the aircraftCountProperty.
     *
     * @return aircraftCountProperty (IntegerProperty)
     */
    public IntegerProperty aircraftCountProperty() {
        return aircraftCountProperty;
    }

    /**
     * Method that returns an instance of LongProperty the messageCountProperty.
     *
     * @return messageCountProperty (LongProperty)
     */
    public LongProperty messageCountProperty() {
        return messageCountProperty;
    }
}
