package ch.epfl.javions.gui;

import ch.epfl.javions.Preconditions;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * This class represents the color gradient used for the trajectory and the aircraft
 *
 * @author M.Schinz
 * @Since Step 9
 */

public final class ColorRamp {

    // Initialisation of constants
    // This constant represent the color gradient "PLASMA" designed by Nathaniel J. Smith and Stefan van der Walt
    public static final ColorRamp PLASMA = new ColorRamp(
            Color.valueOf("0x0d0887ff"), Color.valueOf("0x220690ff"),
            Color.valueOf("0x320597ff"), Color.valueOf("0x40049dff"),
            Color.valueOf("0x4e02a2ff"), Color.valueOf("0x5b01a5ff"),
            Color.valueOf("0x6800a8ff"), Color.valueOf("0x7501a8ff"),
            Color.valueOf("0x8104a7ff"), Color.valueOf("0x8d0ba5ff"),
            Color.valueOf("0x9814a0ff"), Color.valueOf("0xa31d9aff"),
            Color.valueOf("0xad2693ff"), Color.valueOf("0xb6308bff"),
            Color.valueOf("0xbf3984ff"), Color.valueOf("0xc7427cff"),
            Color.valueOf("0xcf4c74ff"), Color.valueOf("0xd6556dff"),
            Color.valueOf("0xdd5e66ff"), Color.valueOf("0xe3685fff"),
            Color.valueOf("0xe97258ff"), Color.valueOf("0xee7c51ff"),
            Color.valueOf("0xf3874aff"), Color.valueOf("0xf79243ff"),
            Color.valueOf("0xfa9d3bff"), Color.valueOf("0xfca935ff"),
            Color.valueOf("0xfdb52eff"), Color.valueOf("0xfdc229ff"),
            Color.valueOf("0xfccf25ff"), Color.valueOf("0xf9dd24ff"),
            Color.valueOf("0xf5eb27ff"), Color.valueOf("0xf0f921ff"));

    //Declaration of the private attribute
    private final List<Color> colorList;
    private final double spaceBetweenColor;

    /**
     * Constructor for the ColorRamp
     *
     * @param color (Color)
     * @throws IllegalArgumentException iff there is less than 2 colors in the args
     */
    public ColorRamp(Color... color) {
        Preconditions.checkArgument(color.length >= 2);
        this.colorList = new ArrayList<>(List.of(color));
        spaceBetweenColor = 1. / colorList.size();
    }

    /**
     * Method that returns the interpolation between two colors
     *
     * @param value (double)
     * @return interpolatedColor (Color)
     */
    public Color at(double value) {
        if (value <= 0)
            return colorList.get(0);
        else if (value >= 1)
            return colorList.get(colorList.size() - 1);
        else {
            int subBoundIndex = (int) Math.floor(value / spaceBetweenColor);
            return colorList.get(subBoundIndex - 1).interpolate(colorList.get(subBoundIndex),
                    (value - (subBoundIndex * spaceBetweenColor)) / spaceBetweenColor);
        }
    }
}
