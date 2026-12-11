package graphgame.model; //package for object

import graphgame.math.CoordinateMapper;     //convert to coordinate
import javafx.scene.canvas.GraphicsContext; //to draw object
import javafx.scene.paint.Color;            //Color of the object

/**
 * Represents a stationary goal target that the player must hit with the laser
 * to clear a stage.
 */
public class Target extends GridEntity {  //Target is GridEntity
    /** Flag indicating whether this target has been struck by the laser. */
    protected boolean hit = false;        //is it hit

    /**
     * Constructs a {@code Target} at the given coordinates with a fixed radius of {@code 0.45}.
     *
     * @param mathX X-coordinate in mathematical units
     * @param mathY Y-coordinate in mathematical units
     */
    public Target(double mathX, double mathY) { //Constructure all target has the same radius
        super(mathX, mathY, 0.45);
    }

    /**
     * Returns whether this target has been hit.
     *
     * @return {@code true} if hit; {@code false} otherwise
     */
    public boolean isHit() { //check it Target is being hit
        return hit;
    }

    /**
     * Sets the hit state of this target.
     *
     * @param hit {@code true} to mark as hit; {@code false} to reset
     */
    public void setHit(boolean hit) { //setter of hit check
        this.hit = hit;
    }

    /**
     * Draws the target circle in gold (unhit) or lime green (hit) with a white border.
     *
     * @param gc     the {@link GraphicsContext} used for drawing
     * @param mapper the {@link CoordinateMapper} translating math coordinates to screen pixels
     */
    @Override
    public void render(GraphicsContext gc, CoordinateMapper mapper) { //draw Target to the stage
        double sx = mapper.toScreenX(mathX);    //position in x-axis
        double sy = mapper.toScreenY(mathY);    //position in y-axis
        double r = radius * mapper.getScale();  //how large the target is

        gc.setFill(hit ? Color.LIMEGREEN : Color.GOLD);         //if it turned to LIMEGREEN if not GOLD
        gc.fillOval(sx - r, sy - r, r * 2, r * 2); //fill the circle with color from above

        gc.setStroke(Color.WHITE);                                //set outline color to be WHITE
        gc.setLineWidth(2);                                       //how thick the outline is
        gc.strokeOval(sx - r, sy - r, r * 2, r * 2); //draw the outline
    }
}