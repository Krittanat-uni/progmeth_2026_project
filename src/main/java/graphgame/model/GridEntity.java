package graphgame.model; //package for game object

import graphgame.math.CoordinateMapper;     //convert to coordinate
import javafx.scene.canvas.GraphicsContext; //use to draw on canvas

/**
 * Abstract base class for all circular objects placed on the mathematical grid
 * (such as targets, obstacles, and portals).
 * <p>
 * Provides shared position, radius, and Euclidean distance collision detection,
 * while delegating custom rendering to concrete subclasses.
 * </p>
 */
public abstract class GridEntity implements Collidable { //GridEntity is Collidable
    /** X-coordinate in mathematical units. */
    protected double mathX;  //x position
    /** Y-coordinate in mathematical units. */
    protected double mathY;  //y position
    /** Collision and visual radius in mathematical units. */
    protected double radius; //size of the circle

    /**
     * Constructs a {@code GridEntity} at the specified mathematical coordinates and radius.
     *
     * @param mathX  X-coordinate in mathematical units
     * @param mathY  Y-coordinate in mathematical units
     * @param radius entity radius in mathematical units
     */
    public GridEntity(double mathX, double mathY, double radius) { //Constructure
        this.mathX = mathX;
        this.mathY = mathY;
        this.radius = radius;
    }

    /**
     * Performs circular hit-testing using Euclidean distance ({@code hypot <= radius}).
     *
     * @param laserX laser X-coordinate in mathematical space
     * @param laserY laser Y-coordinate in mathematical space
     * @return {@code true} if the point lies within or on the entity's radius
     */
    @Override
    public boolean checkCollision(double laserX, double laserY) {
        double distance = Math.hypot(laserX - mathX, laserY - mathY); //distance between laser point and object
        return distance <= radius; //if distance less than or equal to radius then it is collided
    }

    /**
     * Updates entity state for a single animation frame. Subclasses may override to animate.
     *
     * @param deltaTime elapsed time since the previous frame in seconds
     */
    public void update(double deltaTime) {
        //doing nothing this call every frame subclass can override to animate
    }

    /**
     * Renders this entity onto the JavaFX canvas using the provided coordinate mapper.
     *
     * @param gc     the {@link GraphicsContext} used for drawing
     * @param mapper the {@link CoordinateMapper} translating math coordinates to screen pixels
     */
    public abstract void render(GraphicsContext gc, CoordinateMapper mapper); //each subclass use ti draw itself

    /**
     * Returns the entity's X-coordinate in mathematical units.
     *
     * @return mathematical X-coordinate
     */
    public double getMathX() { return mathX; }   //getter mathX

    /**
     * Returns the entity's Y-coordinate in mathematical units.
     *
     * @return mathematical Y-coordinate
     */
    public double getMathY() { return mathY; }   //getter mathY

    /**
     * Returns the entity's radius in mathematical units.
     *
     * @return mathematical radius
     */
    public double getRadius() { return radius; } //getter size
}