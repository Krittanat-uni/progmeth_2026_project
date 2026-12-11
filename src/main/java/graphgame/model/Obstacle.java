package graphgame.model;

import graphgame.math.CoordinateMapper;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Represents a circular hazard on the coordinate grid.
 * <p>
 * Colliding with an {@code Obstacle} immediately halts the laser beam and fails the attempt.
 * </p>
 */
public class Obstacle extends GridEntity {  //Obstacle is GridEntity

    /**
     * Constructs an {@code Obstacle} with custom position and radius.
     *
     * @param mathX  X-coordinate in mathematical units
     * @param mathY  Y-coordinate in mathematical units
     * @param radius hazard radius in mathematical units
     */
    public Obstacle(double mathX, double mathY, double radius) { //Constructure Radius can change
        super(mathX, mathY, radius);
    }

    /**
     * Draws the obstacle as a crimson circle with a dark red border.
     *
     * @param gc     the {@link GraphicsContext} used for drawing
     * @param mapper the {@link CoordinateMapper} translating math coordinates to screen pixels
     */
    @Override
    public void render(GraphicsContext gc, CoordinateMapper mapper) {
        double sx = mapper.toScreenX(mathX);    //position in x-axis
        double sy = mapper.toScreenY(mathY);    //position in y-axis
        double r = radius * mapper.getScale();  //size of the object

        gc.setFill(Color.CRIMSON);  //set object color to CRIMSON
        gc.fillOval(sx - r, sy - r, r * 2, r * 2); //color the object

        gc.setStroke(Color.DARKRED);  //set stroke to DARKRED
        gc.setLineWidth(3);           //set outline width to 3
        gc.strokeOval(sx - r, sy - r, r * 2, r * 2); //draw the outline with info above
    }
}