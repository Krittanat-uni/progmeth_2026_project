package graphgame.math; //Package for Math related

/**
 * Converts between Cartesian mathematical coordinates (origin at canvas center, +Y upward)
 * and JavaFX screen pixel coordinates (origin at top-left, +Y downward).
 */
public class CoordinateMapper {
    private final double width;
    private final double height;
    private final double scale;  //zoom factor

    /**
     * Constructs a {@code CoordinateMapper} for a canvas with the specified pixel dimensions and scale.
     *
     * @param width  canvas width in pixels
     * @param height canvas height in pixels
     * @param scale  number of pixels corresponding to 1 mathematical unit
     */
    public CoordinateMapper(double width, double height, double scale) { //Constructure
        this.width = width;     //900 pixels
        this.height = height;   //600 pixels
        this.scale = scale;     //45 pixels
    }

    /**
     * Converts a mathematical X-coordinate to a screen pixel X-coordinate.
     *
     * @param mathX X-coordinate in mathematical space
     * @return corresponding X-coordinate in screen pixels
     */
    public double toScreenX(double mathX) {
        return (width / 2.0) + (mathX * scale); //to start with center then move to mathX * size of block
    }

    /**
     * Converts a mathematical Y-coordinate to a screen pixel Y-coordinate (inverting the Y-axis).
     *
     * @param mathY Y-coordinate in mathematical space
     * @return corresponding Y-coordinate in screen pixels
     */
    public double toScreenY(double mathY) {
        return (height / 2.0) - (mathY * scale); //to start with center then move mathY * size of block
    }

    /**
     * Returns the scaling factor in pixels per mathematical unit.
     *
     * @return pixels per unit
     */
    public double getScale() { //getter for scale
        return scale;
    }   //getter for scale
}