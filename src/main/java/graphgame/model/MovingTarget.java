package graphgame.model;

import graphgame.math.CoordinateMapper;         //to coordinator
import javafx.scene.canvas.GraphicsContext;     //used to draw
import javafx.scene.paint.Color;                //javaFX color

/**
 * A specialized {@link Target} that oscillates vertically along the Y-axis
 * following a sinusoidal wave ({@code baseY + amplitude * sin(elapsedTime * speed)})
 * until hit.
 */
public class MovingTarget extends Target {  //Moving Target is Target
    private final double baseY;        //It is only move in Y-axis so ew set the original position
    private final double amplitude;    //How far the object will travel
    private final double speed;        //how fast it oscillate
    private double elapsedTime = 0;    //To set how long has passed since it created to set moving position

    /**
     * Constructs a vertically oscillating {@code MovingTarget}.
     *
     * @param mathX     fixed X-coordinate in mathematical units
     * @param mathY     center Y-coordinate of oscillation
     * @param amplitude maximum vertical displacement from {@code mathY}
     * @param speed     angular oscillation speed in radians per second
     */
    public MovingTarget(double mathX, double mathY, double amplitude, double speed) { //constructure
        super(mathX, mathY);            //set position and radius is 0.45
        this.baseY = mathY;
        this.amplitude = amplitude;
        this.speed = speed;
    }

    /**
     * Advances vertical sinusoidal oscillation while the target has not yet been hit.
     *
     * @param deltaTime elapsed time since the previous frame in seconds
     */
    @Override
    public void update(double deltaTime) {  //update for the time being delta time count since animation timer start
        if (!hit) {
            elapsedTime += deltaTime;  //time since start change
            this.mathY = baseY + Math.sin(elapsedTime * speed) * amplitude; //speed is angular speed (-1, 1) * amplitude
        }
    }

    /**
     * Draws the moving target in deep sky blue (unhit) or lime green (hit) with a white border.
     *
     * @param gc     the {@link GraphicsContext} used for drawing
     * @param mapper the {@link CoordinateMapper} translating math coordinates to screen pixels
     */
    @Override
    public void render(GraphicsContext gc, CoordinateMapper mapper) {
        double sx = mapper.toScreenX(mathX);    //position in x-axis
        double sy = mapper.toScreenY(mathY);    //position in y-axis
        double r = radius * mapper.getScale();  //how large th object is

        gc.setFill(hit ? Color.LIMEGREEN : Color.DEEPSKYBLUE);  //if hit turned to LIMEGREEN if not DEEPSKYBLUE
        gc.fillOval(sx - r, sy - r, r * 2, r * 2); //Color with the color above

        gc.setStroke(Color.WHITE);  //set outline color to be WHITE
        gc.setLineWidth(2);         //set outline width
        gc.strokeOval(sx - r, sy - r, r * 2, r * 2);   //draw the outline with the color above
    }
}